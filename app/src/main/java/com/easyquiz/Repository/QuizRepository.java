package com.easyquiz.Repository;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.easyquiz.Database.AppDatabase;
import com.easyquiz.Database.Dao.QuestionDao;
import com.easyquiz.Database.Entity.QuestionEntity;
import com.easyquiz.Domain.QuestionModel;
import com.easyquiz.Domain.QuizAttemptModel;
import com.easyquiz.Network.ApiClient;
import com.easyquiz.Network.ApiService;
import com.easyquiz.Network.Dto.AttemptDto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuizRepository {
    private static final String TAG = "QuizRepository";
    private final Context appContext;
    private final QuestionDao questionDao;
    private final ApiService apiService;

    public QuizRepository(Context context) {
        this.appContext = context.getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(context);
        this.questionDao = db.questionDao();
        this.apiService = ApiClient.getApiService(context);
    }

    /**
     * Tải câu hỏi theo danh mục (Offline cache + Server sync)
     */
    public LiveData<List<QuestionModel>> loadQuestions(int categoryId) {
        MutableLiveData<List<QuestionModel>> liveData = new MutableLiveData<>();

        // 1. Đọc cache Room trước
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<QuestionEntity> cached = questionDao.getQuestionsByCategory(categoryId);
            if (cached != null && !cached.isEmpty()) {
                List<QuestionModel> models = new ArrayList<>();
                for (QuestionEntity entity : cached) {
                    models.add(entity.toModel());
                }
                liveData.postValue(models);
            } else {
                List<QuestionModel> defaults = getDefaultQuestions(categoryId);
                List<QuestionEntity> entities = new ArrayList<>();
                for (QuestionModel m : defaults) {
                    entities.add(QuestionEntity.fromModel(m));
                }
                questionDao.insertAll(entities);
                liveData.postValue(defaults);
            }
        });

        // 2. Nếu là bộ đề do người dùng tự tạo cục bộ (categoryId >= 100), chỉ tải từ Room DB
        if (categoryId >= 100) {
            return liveData;
        }

        // 3. Gọi Server cập nhật đối với các bộ đề hệ thống
        apiService.getQuestionsByCategory(categoryId).enqueue(new Callback<List<QuestionModel>>() {
            @Override
            public void onResponse(@NonNull Call<List<QuestionModel>> call, @NonNull Response<List<QuestionModel>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    List<QuestionModel> questions = response.body();
                    liveData.setValue(questions);

                    // 3. Cập nhật Room
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        List<QuestionEntity> entities = new ArrayList<>();
                        for (QuestionModel m : questions) {
                            entities.add(QuestionEntity.fromModel(m));
                        }
                        questionDao.deleteByCategory(categoryId);
                        questionDao.insertAll(entities);
                    });
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<QuestionModel>> call, @NonNull Throwable t) {
                Log.w(TAG, "Lỗi tải câu hỏi từ server, sử dụng câu hỏi offline/mặc định: " + t.getMessage());
                if (liveData.getValue() == null || liveData.getValue().isEmpty()) {
                    liveData.postValue(getDefaultQuestions(categoryId));
                }
            }
        });

        return liveData;
    }

    /**
     * Nộp bài thi lên server (kèm cơ chế chấm điểm cục bộ nếu offline)
     */
    public LiveData<AttemptDto.SubmitResponse> submitQuiz(AttemptDto.SubmitRequest request) {
        MutableLiveData<AttemptDto.SubmitResponse> liveData = new MutableLiveData<>();
        apiService.submitAttempt(request).enqueue(new Callback<AttemptDto.SubmitResponse>() {
            @Override
            public void onResponse(@NonNull Call<AttemptDto.SubmitResponse> call, @NonNull Response<AttemptDto.SubmitResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    calculateLocalSubmit(request, liveData);
                }
            }

            @Override
            public void onFailure(@NonNull Call<AttemptDto.SubmitResponse> call, @NonNull Throwable t) {
                Log.w(TAG, "Kết nối server thất bại khi nộp bài, chấm điểm cục bộ: " + t.getMessage());
                calculateLocalSubmit(request, liveData);
            }
        });
        return liveData;
    }

    private void calculateLocalSubmit(AttemptDto.SubmitRequest request, MutableLiveData<AttemptDto.SubmitResponse> liveData) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<QuestionEntity> questions = questionDao.getQuestionsByCategory(request.getCategoryId());
            List<QuestionModel> list = new ArrayList<>();
            if (questions != null && !questions.isEmpty()) {
                for (QuestionEntity q : questions) list.add(q.toModel());
            } else {
                list = getDefaultQuestions(request.getCategoryId());
            }

            int correctCount = 0;
            int wrongCount = 0;
            if (request.getAnswers() != null) {
                for (AttemptDto.AnswerItem ans : request.getAnswers()) {
                    for (QuestionModel q : list) {
                        if (q.getId() == ans.getQuestionId()) {
                            if (ans.getSelectedOption() == q.getCorrectOption()) {
                                correctCount++;
                            } else {
                                wrongCount++;
                            }
                            break;
                        }
                    }
                }
            }

            int total = correctCount + wrongCount;
            if (total == 0) total = list.size() > 0 ? list.size() : 10;
            int score = (correctCount * 100) / total;
            boolean isPerfect = score == 100;

            AttemptDto.SubmitResponse resp = new AttemptDto.SubmitResponse(
                    "Đã hoàn thành bài thi!",
                    -(int) (System.currentTimeMillis() % 1000000),
                    score,
                    total,
                    correctCount,
                    wrongCount,
                    request.getDurationSeconds(),
                    isPerfect,
                    null
            );
            liveData.postValue(resp);
        });
    }

    /**
     * Xem lại chi tiết bài thi
     */
    public LiveData<QuizAttemptModel> loadAttemptDetail(int attemptId) {
        MutableLiveData<QuizAttemptModel> liveData = new MutableLiveData<>();
        apiService.getAttemptDetail(attemptId).enqueue(new Callback<QuizAttemptModel>() {
            @Override
            public void onResponse(@NonNull Call<QuizAttemptModel> call, @NonNull Response<QuizAttemptModel> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(@NonNull Call<QuizAttemptModel> call, @NonNull Throwable t) {
                Log.w(TAG, "Lỗi tải chi tiết bài thi từ server: " + t.getMessage());
                liveData.setValue(null);
            }
        });
        return liveData;
    }

    public static List<QuestionModel> getDefaultQuestions(int categoryId) {
        switch (categoryId) {
            case 1:
                return getJavaQuestions(categoryId);
            case 2:
                return getEnglishQuestions(categoryId);
            case 3:
                return getSqlQuestions(categoryId);
            case 4:
                return getGeneralQuestions(categoryId);
            case 5:
                return getDsaQuestions(categoryId);
            case 6:
                return getNetworkQuestions(categoryId);
            default:
                return getGenericQuestions(categoryId);
        }
    }

    private static QuestionModel createQuestion(int id, int catId, String content, String optA, String optB, String optC, String optD, int correct, String exp, String diff) {
        QuestionModel q = new QuestionModel();
        q.setId(id);
        q.setCategoryId(catId);
        q.setContent(content);
        q.setOptionA(optA);
        q.setOptionB(optB);
        q.setOptionC(optC);
        q.setOptionD(optD);
        q.setCorrectOption(correct);
        q.setExplanation(exp);
        q.setDifficulty(diff);
        return q;
    }

    private static List<QuestionModel> getJavaQuestions(int catId) {
        List<QuestionModel> list = new ArrayList<>();
        list.add(createQuestion(101, catId, "Trong Java, từ khóa nào sau đây được sử dụng để kế thừa một lớp (class)?",
                "extends", "implements", "inherits", "super", 0,
                "Trong Java, từ khóa extends dùng để kế thừa một class, implements dùng để triển khai interface.", "Dễ"));
        list.add(createQuestion(102, catId, "Biến static trong một lớp Java thuộc về phạm vi nào?",
                "Thuộc về từng instance (Object)", "Thuộc về bản thân lớp (Class), dùng chung cho mọi đối tượng", "Thuộc về luồng Thread cục bộ", "Thuộc về Garbage Collector", 1,
                "Biến static là biến tĩnh thuộc phạm vi class, được nạp một lần khi tải class và chia sẻ chung.", "Trung bình"));
        list.add(createQuestion(103, catId, "Annotation nào dùng để báo cho trình biên dịch biết phương thức này ghi đè từ lớp cha?",
                "@Overwrite", "@Overload", "@Override", "@Inherit", 2,
                "@Override là annotation chuẩn kiểm tra tính hợp lệ của việc ghi đè phương thức tại thời điểm biên dịch.", "Dễ"));
        list.add(createQuestion(104, catId, "Kiểu dữ liệu nguyên thủy (primitive) nào trong Java chiếm 8 byte bộ nhớ?",
                "int", "float", "double", "short", 2,
                "Kiểu double và long trong Java đều chiếm 64 bit (8 bytes) bộ nhớ.", "Trung bình"));
        list.add(createQuestion(105, catId, "Lớp nào sau đây là lớp cha cao nhất của mọi lớp trong hệ sinh thái Java?",
                "java.lang.Class", "java.lang.Object", "java.lang.System", "java.lang.String", 1,
                "Tất cả các class trong Java mặc định đều kế thừa trực tiếp hoặc gián tiếp từ java.lang.Object.", "Dễ"));
        list.add(createQuestion(106, catId, "Trong Java, từ khóa 'final' khi áp dụng cho biến có ý nghĩa gì?",
                "Biến trở thành hằng số, không thể gán lại giá trị", "Biến tự động giải phóng khỏi bộ nhớ RAM", "Biến có thể kế thừa và mở rộng", "Biến chỉ dùng được trong main", 0,
                "final áp dụng cho biến khiến nó là hằng số; áp dụng cho method ngăn ghi đè; áp dụng cho class ngăn kế thừa.", "Trung bình"));
        list.add(createQuestion(107, catId, "Cấu trúc tập hợp (Collection) nào trong Java KHÔNG cho phép lưu trữ các phần tử trùng lặp?",
                "List", "ArrayList", "Set (HashSet)", "Vector", 2,
                "Interface Set đảm bảo tính duy nhất, không chứa bất kỳ 2 phần tử nào thỏa mãn e1.equals(e2).", "Trung bình"));
        list.add(createQuestion(108, catId, "Cơ chế nào của máy ảo JVM tự động thu hồi bộ nhớ của các đối tượng không còn được tham chiếu?",
                "Garbage Collection (GC)", "Memory Defragmenter", "Pointer Cleaner", "Process Terminator", 0,
                "Bộ thu gom rác Garbage Collector (GC) tự động quét Heap và thu hồi bộ nhớ không còn tham chiếu.", "Trung bình"));
        list.add(createQuestion(109, catId, "Từ phiên bản Java 8 trở đi, Interface có thể chứa phương thức có thân hàm không?",
                "Không thể, Interface chỉ được khai báo method trừu tượng", "Có, thông qua default method hoặc static method", "Chỉ khi kế thừa từ Abstract Class", "Chỉ được phép trong các gói nội bộ Oracle", 1,
                "Java 8 cho phép default và static method trong Interface để hỗ trợ tương thích ngược cho Lambda.", "Khó"));
        list.add(createQuestion(110, catId, "Khối lệnh nào trong cấu trúc try-catch-finally luôn luôn được thực thi?",
                "Khối try", "Khối catch", "Khối finally", "Khối throw", 2,
                "Khối finally luôn được thực thi dù ngoại lệ có xảy ra hay không, thường dùng để đóng kết nối tài nguyên.", "Dễ"));
        return list;
    }

    private static List<QuestionModel> getEnglishQuestions(int catId) {
        List<QuestionModel> list = new ArrayList<>();
        list.add(createQuestion(201, catId, "Thuật ngữ 'Refactoring' trong kỹ nghệ phần mềm có nghĩa là gì?",
                "Tái cấu trúc mã nguồn mà không thay đổi hành vi bên ngoài", "Viết lại toàn bộ hệ thống từ đầu", "Bổ sung thêm tính năng mới cho phần mềm", "Xóa bỏ các đoạn mã cũ không dùng", 0,
                "Refactoring là kỹ thuật tối ưu mã nguồn bên trong giúp code sạch và dễ bảo trì mà không đổi chức năng.", "Dễ"));
        list.add(createQuestion(202, catId, "Từ viết tắt 'API' có nghĩa tiếng Anh là gì?",
                "Automated Programming Interface", "Application Programming Interface", "Advanced Program Integration", "Application Protocol Interchange", 1,
                "API là giao diện lập trình ứng dụng, cho phép hai phần mềm tương tác và trao đổi dữ liệu với nhau.", "Dễ"));
        list.add(createQuestion(203, catId, "Trong hệ thống quản lý mã nguồn Git, thao tác 'commit' dùng để làm gì?",
                "Đẩy code lên server từ xa", "Tải phiên bản mới nhất về", "Lưu lại các thay đổi vào kho lưu trữ cục bộ (local repo)", "Hủy bỏ toàn bộ các thay đổi", 2,
                "git commit ghi lại snapshot các tập tin đã được stage vào lịch sử Git cục bộ.", "Dễ"));
        list.add(createQuestion(204, catId, "Thuật ngữ 'Bug' (lỗi phần mềm) bắt nguồn lịch sử từ sự kiện nào?",
                "Một con bướm đêm gây chập rơ-le máy tính Mark II năm 1947", "Từ lóng quân đội chỉ sự cố tín hiệu", "Lập trình viên viết sai chính tả trong tài liệu", "Tên viết tắt của một nhà khoa học", 0,
                "Grace Hopper và nhóm nghiên cứu tìm thấy một con bướm mắc kẹt trong rơ-le máy tính Mark II và ghi chú 'First actual case of bug being found'.", "Trung bình"));
        list.add(createQuestion(205, catId, "Từ 'Deprecated' khi gắn với một hàm hay thư viện có nghĩa là gì?",
                "Đã bị xóa bỏ và cấm hoàn toàn", "Đã lỗi thời và khuyến cáo không nên tiếp tục sử dụng", "Là tính năng mới phát hành trong phiên bản mới", "Tính năng thử nghiệm có tốc độ cao", 1,
                "Deprecated cảnh báo nhà phát triển rằng API này có thể bị loại bỏ trong các phiên bản tương lai.", "Trung bình"));
        list.add(createQuestion(206, catId, "'Agile Development' là phương pháp luận phát triển phần mềm tập trung vào điều gì?",
                "Phát triển lặp ngắn và linh hoạt thích ứng nhanh với thay đổi", "Viết bản đặc tả kỹ thuật hàng trăm trang trước khi code", "Không cần kiểm thử phần mềm", "Chỉ làm việc độc lập một người", 0,
                "Agile nhấn mạnh sự hợp tác, phân phối sản phẩm theo từng chu kỳ ngắn (Sprint) và linh hoạt thích ứng yêu cầu.", "Dễ"));
        list.add(createQuestion(207, catId, "Từ nào đồng nghĩa với hành động 'Deploy' một ứng dụng?",
                "Compile", "Release / Triển khai lên môi trường máy chủ thực tế", "Debug", "Refactor", 1,
                "Deployment là bước triển khai mã nguồn đã build lên server để người dùng cuối truy cập sử dụng.", "Dễ"));
        list.add(createQuestion(208, catId, "'IDE' là viết tắt của cụm từ tiếng Anh nào?",
                "Integrated Development Environment", "Internal Data Engine", "Interface Design Editor", "Internet Developer Enterprise", 0,
                "IDE là môi trường phát triển tích hợp (ví dụ: IntelliJ, Android Studio, VS Code).", "Dễ"));
        list.add(createQuestion(209, catId, "Thuật ngữ 'Responsive Web Design' nghĩa là gì?",
                "Giao diện web tự động co giãn tối ưu theo kích thước màn hình", "Trang web phản hồi dưới 1 mili-giây", "Trang web chỉ dành cho máy tính để bàn", "Trang web có hỗ trợ nhiều hiệu ứng", 0,
                "Responsive Design đảm bảo giao diện web hiển thị hoàn hảo trên điện thoại, máy tính bảng và màn hình lớn.", "Dễ"));
        list.add(createQuestion(210, catId, "Thuật ngữ 'CI/CD' đại diện cho quy trình tự động hóa nào?",
                "Continuous Integration & Continuous Delivery/Deployment", "Code Inspection & Code Debugging", "Computer Interface Design", "Central Information Database", 0,
                "CI/CD tự động hóa kiểm thử mã nguồn, tích hợp liên tục và phát hành phần mềm lên server.", "Trung bình"));
        return list;
    }

    private static List<QuestionModel> getSqlQuestions(int catId) {
        List<QuestionModel> list = new ArrayList<>();
        list.add(createQuestion(301, catId, "Mệnh đề nào trong SQL dùng để lọc các dòng dữ liệu thỏa mãn điều kiện?",
                "ORDER BY", "WHERE", "GROUP BY", "HAVING", 1,
                "Mệnh đề WHERE lọc các bản ghi trước khi thực hiện các phép gom nhóm hoặc hàm tổng hợp.", "Dễ"));
        list.add(createQuestion(302, catId, "Khóa chính (Primary Key) trong cơ sở dữ liệu quan hệ có đặc điểm gì?",
                "Có thể chứa giá trị trùng lặp", "Duy nhất và không được phép chứa giá trị NULL", "Luôn phải là kiểu chuỗi ký tự", "Chỉ được tạo tối đa 1 cột duy nhất", 1,
                "Primary Key định danh duy nhất mỗi bản ghi trong bảng và tuyệt đối không nhận giá trị NULL.", "Dễ"));
        list.add(createQuestion(303, catId, "Câu lệnh nào dùng để thêm dữ liệu mới vào bảng trong SQL?",
                "UPDATE", "INSERT INTO", "ADD ROW", "ALTER TABLE", 1,
                "INSERT INTO table_name (columns) VALUES (values) dùng để thêm hàng mới vào bảng.", "Dễ"));
        list.add(createQuestion(304, catId, "Phép nối nào trả về tất cả các hàng từ bảng bên trái và các hàng khớp từ bảng bên phải?",
                "INNER JOIN", "RIGHT JOIN", "LEFT JOIN", "FULL OUTER JOIN", 2,
                "LEFT JOIN (hoặc LEFT OUTER JOIN) trả về mọi hàng từ bảng trái, điền NULL nếu bảng phải không khớp.", "Trung bình"));
        list.add(createQuestion(305, catId, "Mệnh đề nào dùng để gom nhóm các hàng có cùng giá trị lại để tính toán hàm tổng hợp?",
                "GROUP BY", "ORDER BY", "SORT BY", "CLUSTER BY", 0,
                "GROUP BY kết hợp cùng COUNT, SUM, AVG để tổng hợp dữ liệu theo các tiêu chí nhóm.", "Dễ"));
        list.add(createQuestion(306, catId, "Tính chất 'Atomicity' (Tính nguyên tử) trong mô hình ACID của giao dịch có nghĩa là gì?",
                "Giao dịch phải thành công toàn bộ hoặc bị hủy bỏ toàn bộ (không nửa vời)", "Dữ liệu luôn được mã hóa hai lớp", "Các giao dịch chạy song song không thấy nhau", "Dữ liệu được ghi vĩnh viễn vào đĩa", 0,
                "Atomicity đảm bảo một transaction là một khối thống nhất: all or nothing.", "Trung bình"));
        list.add(createQuestion(307, catId, "Mục đích chính của việc tạo Index (Chỉ mục) trên một cột là gì?",
                "Tiết kiệm dung lượng ổ cứng", "Tăng tốc độ truy vấn tìm kiếm dữ liệu", "Khóa bảng ngăn không cho sửa dữ liệu", "Tự động sao lưu dữ liệu sang đám mây", 1,
                "Index tạo cấu trúc cây (B-Tree) giúp máy chủ tìm kiếm nhanh hơn thay vì quét tuần tự toàn bảng (Full Table Scan).", "Trung bình"));
        list.add(createQuestion(308, catId, "Câu lệnh nào dùng để xóa toàn bộ dữ liệu trong bảng nhanh nhất mà không xóa cấu trúc bảng?",
                "DROP TABLE", "TRUNCATE TABLE", "REMOVE TABLE", "DELETE ALL", 1,
                "TRUNCATE giải phóng toàn bộ trang dữ liệu nhanh hơn DELETE vì không ghi log chi tiết từng hàng.", "Trung bình"));
        list.add(createQuestion(309, catId, "Hàm tổng hợp nào trong SQL dùng để tính giá trị trung bình của một cột số?",
                "SUM()", "COUNT()", "AVG()", "MEDIAN()", 2,
                "Hàm AVG(column) tính trung bình cộng của tất cả các giá trị không NULL trong cột.", "Dễ"));
        list.add(createQuestion(310, catId, "Khóa ngoại (Foreign Key) có vai trò gì trong quan hệ giữa các bảng?",
                "Thiết lập liên kết toàn vẹn tham chiếu tới khóa chính của bảng khác", "Làm mật khẩu bảo mật cơ sở dữ liệu", "Tăng tốc độ kết nối internet tới database", "Ngăn chặn người dùng đăng nhập hệ thống", 0,
                "Foreign Key đảm bảo rằng giá trị của cột phải tồn tại trong bảng cha được tham chiếu.", "Dễ"));
        return list;
    }

    private static List<QuestionModel> getGeneralQuestions(int catId) {
        List<QuestionModel> list = new ArrayList<>();
        list.add(createQuestion(401, catId, "Ai được tôn vinh là 'Cha đẻ của khoa học máy tính hiện đại'?",
                "Bill Gates", "Alan Turing", "Steve Jobs", "Charles Babbage", 1,
                "Alan Turing đã đặt nền móng lý thuyết với cỗ máy Turing và máy giải mã Enigma trong Thế chiến II.", "Dễ"));
        list.add(createQuestion(402, catId, "Hệ đếm nhị phân (Binary) chỉ sử dụng hai chữ số nào?",
                "0 và 1", "1 và 2", "0 và 9", "1 và 10", 0,
                "Hệ nhị phân là hệ cơ số 2 chỉ gồm các bit 0 (tắt) và 1 (bật).", "Dễ"));
        list.add(createQuestion(403, catId, "Tiền thân của mạng Internet toàn cầu ngày nay là mạng nào?",
                "ARPANET", "USENET", "ETHERNET", "NSFNET", 0,
                "ARPANET do Bộ Quốc phòng Mỹ tài trợ năm 1969 là mạng truyền gói tin đầu tiên trên thế giới.", "Trung bình"));
        list.add(createQuestion(404, catId, "Đơn vị nhỏ nhất của thông tin kỹ thuật số là gì?",
                "Byte", "Bit", "Nibble", "Pixel", 1,
                "Bit (Binary Digit) là đơn vị cơ bản nhất, biểu diễn giá trị 0 hoặc 1.", "Dễ"));
        list.add(createQuestion(405, catId, "Ai là nữ lập trình viên đầu tiên trên thế giới, viết thuật toán cho máy tính cơ học của Babbage?",
                "Ada Lovelace", "Grace Hopper", "Margaret Hamilton", "Marie Curie", 0,
                "Bà Ada Lovelace viết thuật toán tính số Bernoulli cho Analytical Engine năm 1843.", "Dễ"));
        list.add(createQuestion(406, catId, "Giao thức nào bảo mật mã hóa truyền tải dữ liệu trên trang web hiện nay?",
                "HTTP", "HTTPS", "FTP", "Telnet", 1,
                "HTTPS sử dụng giao thức mã hóa TLS/SSL để bảo vệ tính bí mật và toàn vẹn của dữ liệu gửi qua web.", "Dễ"));
        list.add(createQuestion(407, catId, "Phân ngành AI có khả năng tự học từ dữ liệu mà không cần lập trình từng quy tắc gọi là gì?",
                "Machine Learning (Học máy)", "Cloud Computing", "Blockchain", "Internet of Things", 0,
                "Machine Learning huấn luyện các mô hình thống kê trên dữ liệu để tự động đưa ra dự đoán và quyết định.", "Dễ"));
        list.add(createQuestion(408, catId, "Theo chuẩn nhị phân máy tính, 1 Gigabyte (GB) tương đương bao nhiêu Megabyte (MB)?",
                "100 MB", "512 MB", "1000 MB", "1024 MB", 3,
                "Trong hệ đếm nhị phân máy tính (2^10), 1 GB = 1024 MB.", "Dễ"));
        list.add(createQuestion(409, catId, "Bộ vi xử lý trung tâm điều khiển toàn bộ hoạt động của máy tính viết tắt là gì?",
                "RAM", "GPU", "CPU", "SSD", 2,
                "CPU (Central Processing Unit) là bộ não xử lý các lệnh và tính toán số học/logic của hệ thống.", "Dễ"));
        list.add(createQuestion(410, catId, "Chuẩn kết nối không dây tầm ngắn phổ biến nhất cho tai nghe và phụ kiện điện thoại là gì?",
                "NFC", "Wi-Fi Direct", "Bluetooth", "Zigbee", 2,
                "Bluetooth là chuẩn truyền thông không dây băng tần 2.4 GHz kết nối tiện lợi khoảng cách ngắn.", "Dễ"));
        return list;
    }

    private static List<QuestionModel> getDsaQuestions(int catId) {
        List<QuestionModel> list = new ArrayList<>();
        list.add(createQuestion(501, catId, "Cấu trúc dữ liệu Ngăn xếp (Stack) hoạt động theo nguyên lý nào?",
                "FIFO (First In First Out)", "LIFO (Last In First Out)", "LILO (Last In Last Out)", "Random Access", 1,
                "Stack hoạt động theo LIFO: phần tử được đưa vào cuối cùng sẽ là phần tử đầu tiên được lấy ra.", "Dễ"));
        list.add(createQuestion(502, catId, "Cấu trúc dữ liệu Hàng đợi (Queue) hoạt động theo nguyên lý nào?",
                "FIFO (First In First Out)", "LIFO (Last In First Out)", "Priority Only", "Reversible Stack", 0,
                "Queue hoạt động theo FIFO: ai đến trước được phục vụ trước.", "Dễ"));
        list.add(createQuestion(503, catId, "Độ phức tạp thời gian trung bình của thuật toán sắp xếp QuickSort là gì?",
                "O(n)", "O(n log n)", "O(n^2)", "O(log n)", 1,
                "QuickSort chia để trị, trung bình tốn O(n log n), xấu nhất tốn O(n^2) khi chọn pivot không tốt.", "Trung bình"));
        list.add(createQuestion(504, catId, "Cấu trúc dữ liệu nào cho phép tìm kiếm phần tử theo khóa với thời gian trung bình O(1)?",
                "Linked List", "Binary Search Tree", "Hash Table (HashMap)", "Array", 2,
                "Bảng băm (Hash Table) dùng hàm hash để định vị trực tiếp vị trí phần tử trong mảng.", "Dễ"));
        list.add(createQuestion(505, catId, "Thuật toán tìm kiếm nhị phân (Binary Search) yêu cầu danh sách đầu vào phải thỏa mãn điều kiện gì?",
                "Kích thước mảng phải chẵn", "Danh sách đã được sắp xếp", "Mảng chỉ chứa số nguyên dương", "Không được có phần tử trùng lặp", 1,
                "Binary Search chỉ hoạt động chính xác khi các phần tử đã được sắp xếp tăng dần hoặc giảm dần.", "Dễ"));
        list.add(createQuestion(506, catId, "Thuật toán duyệt đồ thị theo chiều rộng (BFS) sử dụng cấu trúc dữ liệu nào?",
                "Ngăn xếp (Stack)", "Hàng đợi (Queue)", "Cây nhị phân", "Bảng băm", 1,
                "BFS duyệt từng lớp đỉnh kề bằng cách đẩy các đỉnh lân cận vào Queue.", "Trung bình"));
        list.add(createQuestion(507, catId, "Trong Cây nhị phân tìm kiếm (BST), mọi nút con bên trái luôn có giá trị như thế nào so với nút cha?",
                "Luôn nhỏ hơn giá trị nút cha", "Luôn lớn hơn giá trị nút cha", "Luôn bằng giá trị nút cha", "Không có quy tắc cố định", 0,
                "Đặc tính BST: Left < Root < Right cho phép tìm kiếm O(log n).", "Dễ"));
        list.add(createQuestion(508, catId, "Ưu điểm nổi bật của Danh sách liên kết (Linked List) so với Mảng tĩnh (Array) là gì?",
                "Thêm/xóa phần tử linh hoạt không cần dời chỗ cả khối nhớ", "Truy cập ngẫu nhiên O(1)", "Tiết kiệm dung lượng RAM hơn mảng", "Tối ưu bộ nhớ đệm CPU cache hơn", 0,
                "Linked List cấp phát bộ nhớ động theo từng node nối bằng con trỏ, chèn xóa O(1) nếu đã biết vị trí.", "Trung bình"));
        list.add(createQuestion(509, catId, "Độ phức tạp thời gian trong trường hợp xấu nhất của tìm kiếm tuyến tính (Linear Search) là gì?",
                "O(1)", "O(log n)", "O(n)", "O(n^2)", 2,
                "Nếu phần tử cần tìm nằm ở cuối mảng hoặc không tồn tại, ta phải duyệt qua toàn bộ n phần tử.", "Dễ"));
        list.add(createQuestion(510, catId, "Trong lập trình, phương thức tự gọi lại chính nó được gọi là kỹ thuật gì?",
                "Đa hình (Polymorphism)", "Đóng gói (Encapsulation)", "Đệ quy (Recursion)", "Kế thừa (Inheritance)", 2,
                "Đệ quy giải quyết bài toán lớn bằng cách chia nhỏ bài toán thành các trường hợp cơ sở tương tự.", "Dễ"));
        return list;
    }

    private static List<QuestionModel> getNetworkQuestions(int catId) {
        List<QuestionModel> list = new ArrayList<>();
        list.add(createQuestion(601, catId, "Mô hình mạng chuẩn OSI bao gồm bao nhiêu tầng?",
                "4 tầng", "5 tầng", "7 tầng", "8 tầng", 2,
                "Mô hình OSI gồm 7 tầng: Vật lý, Liên kết dữ liệu, Mạng, Giao vận, Phiên, Trình diễn, Ứng dụng.", "Dễ"));
        list.add(createQuestion(602, catId, "Tầng nào trong mô hình OSI chịu trách nhiệm định tuyến địa chỉ IP giữa các mạng?",
                "Tầng Liên kết dữ liệu (Data Link)", "Tầng Mạng (Network Layer)", "Tầng Vận chuyển (Transport Layer)", "Tầng Ứng dụng (Application)", 1,
                "Tầng Mạng (Network) xử lý địa chỉ logic (IP) và định tuyến gói tin (Routing).", "Dễ"));
        list.add(createQuestion(603, catId, "Giao thức nào thiết lập kết nối tin cậy và kiểm soát lỗi bằng cơ chế bắt tay 3 bước (3-way handshake)?",
                "UDP", "TCP", "ICMP", "ARP", 1,
                "TCP đảm bảo gửi nhận dữ liệu tin cậy, không mất gói thông qua bắt tay SYN, SYN-ACK, ACK.", "Dễ"));
        list.add(createQuestion(604, catId, "Hệ thống phân giải tên miền (ví dụ: google.com) thành địa chỉ IP viết tắt là gì?",
                "DHCP", "NAT", "DNS", "SNMP", 2,
                "DNS (Domain Name System) hoạt động như danh bạ internet, ánh xạ domain name sang địa chỉ IP.", "Dễ"));
        list.add(createQuestion(605, catId, "Cổng mặc định (Default Port) của giao thức web bảo mật HTTPS là cổng nào?",
                "80", "21", "22", "443", 3,
                "HTTP dùng cổng 80, HTTPS dùng cổng 443, SSH dùng cổng 22, FTP dùng cổng 21.", "Dễ"));
        list.add(createQuestion(606, catId, "Giao thức nào tự động cấp phát địa chỉ IP cho các máy trạm khi kết nối vào mạng?",
                "DHCP", "DNS", "FTP", "SMTP", 0,
                "DHCP (Dynamic Host Configuration Protocol) tự động gán địa chỉ IP, subnet mask, gateway cho client.", "Dễ"));
        list.add(createQuestion(607, catId, "Tường lửa (Firewall) trong an ninh mạng có vai trò quan trọng nhất là gì?",
                "Tăng tốc độ đường truyền internet", "Kiểm soát và ngăn chặn lưu lượng mạng trái phép dựa theo chính sách bảo mật", "Thay thế modem và bộ phát sóng wifi", "Tự động phát hiện lỗi phần cứng máy tính", 1,
                "Firewall kiểm tra các gói tin đến và đi để ngăn chặn xâm nhập và phần mềm độc hại.", "Dễ"));
        list.add(createQuestion(608, catId, "Loại hình tấn công làm quá tải hệ thống bằng lưu lượng truy cập khổng lồ từ nhiều nguồn gọi là gì?",
                "Phishing", "DDoS (Distributed Denial of Service)", "Man-in-the-Middle", "Ransomware", 1,
                "Tấn công DDoS sử dụng mạng botnet để làm tràn ngập băng thông và tài nguyên máy chủ mục tiêu.", "Dễ"));
        list.add(createQuestion(609, catId, "Địa chỉ IPv4 tiêu chuẩn có độ dài là bao nhiêu bit?",
                "16 bit", "32 bit", "64 bit", "128 bit", 1,
                "IPv4 gồm 32 bit chia làm 4 octet (ví dụ 192.168.1.1). IPv6 gồm 128 bit.", "Dễ"));
        list.add(createQuestion(610, catId, "Lệnh nào trong cửa sổ dòng lệnh dùng để kiểm tra độ trễ và khả năng kết nối tới một máy chủ?",
                "traceroute", "netstat", "ping", "ipconfig", 2,
                "Lệnh ping gửi các gói tin ICMP Echo Request tới địa chỉ mục tiêu và đo thời gian phản hồi Round Trip Time.", "Dễ"));
        return list;
    }

    private static List<QuestionModel> getGenericQuestions(int catId) {
        List<QuestionModel> list = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            list.add(createQuestion(catId * 100 + i, catId,
                    "Câu hỏi " + i + ": Nguyên lý kiến trúc cốt lõi và phương pháp triển khai trong học phần #" + catId,
                    "Nguyên lý đóng gói và tái sử dụng mô-đun",
                    "Cơ chế tối ưu hóa hiệu năng và bộ nhớ",
                    "Quy trình kiểm thử tích hợp tự động",
                    "Giải pháp bảo mật và phân quyền truy cập",
                    (i % 4),
                    "Lời giải chi tiết: Nắm vững các khái niệm cơ bản để vận dụng giải quyết bài toán thực tế.",
                    i <= 3 ? "Dễ" : (i <= 7 ? "Trung bình" : "Khó")));
        }
        return list;
    }

    /**
     * Lấy lịch sử làm bài (kết hợp lịch sử cục bộ theo tài khoản + đồng bộ từ server)
     */
    public LiveData<List<QuizAttemptModel>> loadAttemptHistory() {
        MutableLiveData<List<QuizAttemptModel>> liveData = new MutableLiveData<>();
        com.easyquiz.Helper.SessionManager sessionManager = new com.easyquiz.Helper.SessionManager(appContext);
        int currentUserId = sessionManager.getCurrentUserId();
        List<QuizAttemptModel> localAttempts = com.easyquiz.Helper.LocalHistoryHelper.getAttempts(appContext, currentUserId);
        liveData.setValue(localAttempts);

        if (!sessionManager.isLoggedIn()) {
            return liveData;
        }

        apiService.getAttemptHistory().enqueue(new Callback<List<QuizAttemptModel>>() {
            @Override
            public void onResponse(@NonNull Call<List<QuizAttemptModel>> call, @NonNull Response<List<QuizAttemptModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<QuizAttemptModel> merged = new ArrayList<>(localAttempts);
                    java.util.HashSet<Integer> seenIds = new java.util.HashSet<>();
                    for (QuizAttemptModel local : localAttempts) {
                        if (local.getId() > 0) {
                            seenIds.add(local.getId());
                        }
                    }
                    for (QuizAttemptModel remote : response.body()) {
                        if (remote.getId() <= 0 || !seenIds.contains(remote.getId())) {
                            merged.add(remote);
                        }
                    }
                    liveData.setValue(merged);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<QuizAttemptModel>> call, @NonNull Throwable t) {
                Log.w(TAG, "Lỗi tải lịch sử bài thi từ server, dùng lịch sử cục bộ: " + t.getMessage());
            }
        });
        return liveData;
    }

    /**
     * Toggle bookmark câu hỏi khó
     */
    public void toggleBookmark(int questionId, boolean newStatus) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            questionDao.updateBookmark(questionId, newStatus);
        });
        apiService.toggleBookmark(questionId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {}
            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Log.e(TAG, "Lỗi cập nhật bookmark lên server: " + t.getMessage());
            }
        });
    }
}
