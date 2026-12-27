package raisetech.StudentManagement.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester.MockMvcRequestBuilder;
import raisetech.StudentManagement.data.Student;
import raisetech.StudentManagement.data.StudentCourse;
import raisetech.StudentManagement.domain.StudentDetail;
import raisetech.StudentManagement.service.StudentService;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private StudentService service;

  private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

  @Test
  void 受講生詳細の一覧検索が実行できて空のリストが返ってくること() throws Exception {
    when(service.searchStudentList()).thenReturn(List.of());

    mockMvc.perform(get("/studentList"))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));

    verify(service, times(1)).searchStudentList();
  }


  @Test
  void 受講生詳細の受講生で適切な値を入力した際に入力チェックに異常が発生しないこと_正常系() {
    Student student = new Student();
    student.setStudentId("15");
    student.setName("CapliCorn");
    student.setRuby("かぷり　こーん");
    student.setNickname("こーん");
    student.setEmail("corn@email.com");
    student.setAddress("東京都");
    student.setPhone("06056781234");
    student.setAge("25");
    student.setGender("Male");
    student.setRemark("無色");
    student.setDeleted(false);

    Set<ConstraintViolation<Student>> violations = validator.validate(student);

    assertThat(violations.size()).isEqualTo(0);
  }

  @Test
  void 受講生詳細の受講生でIDに数字以外を用いたときに入力チェックに掛かること_異常系() {
    Student student = new Student();
    student.setStudentId("テストです。");
    student.setName("CapliCorn");
    student.setRuby("かぷり　こーん");
    student.setNickname("こーん");
    student.setEmail("corn@email.com");
    student.setAddress("東京都");
    student.setPhone("06056781234");
    student.setAge("25");
    student.setGender("Male");
    student.setRemark("無色");
    student.setDeleted(false);

    Set<ConstraintViolation<Student>> violations = validator.validate(student);

    assertThat(violations.size()).isEqualTo(1);
    assertThat(violations).extracting("message").containsOnly("数字のみ入力する様にして下さい。");
  }


  @Test
  void 受講生詳細の検索が実行できて空で返ってくることること() throws Exception {
    String studentId = "999";
    mockMvc.perform(get("/student/{studentId}", studentId))
        .andExpect(status().isOk());

    verify(service, times(1)).searchStudent(studentId);
  }


  @Test
  void 受講生詳細の登録が実行できて空で返ってくること() throws Exception {
    // リクエストデータは適切に構築して入力チェックの検証も兼ねている。
    // 本来であれば返りは登録されたデータが入るが、モック化すると意味がないためレスポンスは作らない。
    mockMvc.perform(post("/registerStudent").contentType(MediaType.APPLICATION_JSON).content(
        """
            {
                "student": {
                  "name" :"ShinjikeKouji",
                  "ruby" :"えなみ　しんじ",
                  "nickname" :"しんじ",
                  "email" :"shinji@email.com",
                  "address" :"大阪府",
                  "phone" :"07012345678",
                  "age" :"45",
                  "gender" :"Gray",
                  "remark" :"会社員"
                },
                "studentCourseList" : [
                  {
                    "courseName" :"Java基礎"
                  }
                ]
            }
            """
        ))
        .andExpect(status().isOk());

    verify(service, times(1)).registerStudent(any());
  }


  @Test
  void 受講生詳細の検索が実行できること() throws Exception {

    // ① テスト用の受講生データを作成
    Student student = new Student();
    student.setStudentId("15");
    student.setName("CapliCorn");

    // ② 受講生詳細を作成
    StudentDetail studentDetail = new StudentDetail();
    studentDetail.setStudent(student);
    studentDetail.setStudentCourseList(List.of());

    // ③ Serviceの戻り値を設定
    when(service.searchStudent("15")).thenReturn(studentDetail);

    // ④ GETリクエストを実行して結果を確認
    mockMvc.perform(get("/student/15"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.student.studentId").value("15"))
        .andExpect(jsonPath("$.student.name").value("CapliCorn"));

    // ⑤ Serviceが1回呼び出されたことを確認
    verify(service, times(1)).searchStudent("15");
  }


  @Test
  void 受講生コースで適切な値を入力した際に入力チェックに異常が発生しないこと_正常系() {
    StudentCourse studentCourse = new StudentCourse();
    studentCourse.setCourseId("12");
    studentCourse.setStudentId("9");
    studentCourse.setCourseName("Web制作");
    studentCourse.setStartDate(LocalDateTime.of(2026, 9, 26, 21, 14, 11));
    studentCourse.setEndDate(LocalDateTime.of(2027,9,26,21,14,11));

    Set<ConstraintViolation<StudentCourse>> violations = validator.validate(studentCourse);

    assertThat(violations.size()).isEqualTo(0);
  }

  @Test
  void 受講生コースでコース名が空欄の場合に入力チェックに掛かること_異常系() {
    StudentCourse studentCourse = new StudentCourse();
    studentCourse.setCourseId("12");
    studentCourse.setStudentId("9");
    studentCourse.setCourseName(" ");
    studentCourse.setStartDate(LocalDateTime.of(2026, 9, 26, 21, 14, 11));
    studentCourse.setEndDate(LocalDateTime.of(2027,9,26,21,14,11));

    Set<ConstraintViolation<StudentCourse>> violations = validator.validate(studentCourse);

    assertThat(violations.size()).isEqualTo(1);
  }
}