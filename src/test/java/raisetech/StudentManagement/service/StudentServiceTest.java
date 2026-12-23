package raisetech.StudentManagement.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import raisetech.StudentManagement.controller.converter.StudentConverter;
import raisetech.StudentManagement.data.Student;
import raisetech.StudentManagement.data.StudentCourse;
import raisetech.StudentManagement.domain.StudentDetail;
import raisetech.StudentManagement.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

  @Mock
  private StudentRepository repository;

  @Mock
  private StudentConverter converter;

  private StudentService sut;

  @BeforeEach
  void before() {
    sut = new StudentService(repository, converter);
  }

  @Test
  void 受講生詳細の一覧検索_正常系テスト_リポジトリとコンバータの処理が適切に呼び出せていること() {
   // 事前準備　　Mock（Stub）化
   //List<StudentDetail> expected = new ArrayList<>();
    List<Student> studentList = new ArrayList<>();
    List<StudentCourse> studentCourseList = new ArrayList<>();

    Mockito.when(repository.search()).thenReturn(studentList);
    Mockito.when(repository.searchStudentCourseList()).thenReturn(studentCourseList);

    // 実行
    sut.searchStudentList();

    // initStudentsCourseを呼び出す
    // sui.initStudentsCourse();

    // 検証（適切な呼び出しが行われているか否かのテスト）
    //Assertions.assertEquals(expected, actual);
    Mockito.verify(repository, times(1)).search();
    Mockito.verify(repository, times(1)).searchStudentCourseList();
    Mockito.verify(converter, times(1)).convertStudentDetails(studentList, studentCourseList);

    // 後処理
    // ここで DB を元に戻す。
  }

  @Test
  void 受講生詳細の一覧検索_異常系テスト１_受講生情報の検索で例外が発生すること() {
    // 事前準備
    Mockito.when(repository.search()).thenThrow(new RuntimeException("DB接続Error"));

    // 実行・検証
    Assertions.assertThrows(RuntimeException.class, () -> sut.searchStudentList());

    // 検証
    Mockito.verify(repository, times(1)).search();
    Mockito.verify(repository, times(0)).searchStudentCourseList();
    Mockito.verify(converter, times(0)).convertStudentDetails(anyList(), anyList());
  }

  @Test
  void 受講生詳細の一覧検索_異常系テスト２_受講生コース情報の検索で例外が発生すること() {
    // 事前準備
    List<Student> studentList = new ArrayList<>();

    Mockito.when(repository.search()).thenReturn(studentList);
    Mockito.when(repository.searchStudentCourseList()).thenThrow(new RuntimeException("DB接続Error"));

    // 実行・検証
    Assertions.assertThrows(RuntimeException.class, () -> sut.searchStudentList());

    // 検証
    Mockito.verify(repository, times(1)).search();
    Mockito.verify(repository, times(1)).searchStudentCourseList();
    Mockito.verify(converter, times(0)).convertStudentDetails(Mockito.anyList(), Mockito.anyList());
  }

  @Test
  void 受講生詳細の一覧検索_異常系テスト３_コンバータの処理で例外が発生すること() {
    // 事前準備
    List<Student> studentList = new ArrayList<>();
    List<StudentCourse> studentCourseList = new ArrayList<>();

    Mockito.when(repository.search()).thenReturn(studentList);
    Mockito.when(repository.searchStudentCourseList()).thenReturn(studentCourseList);
    Mockito.when(converter.convertStudentDetails(studentList, studentCourseList)).thenThrow(new RuntimeException("変換処理Error"));

    // 実行・検証
    Assertions.assertThrows(RuntimeException.class, () -> sut.searchStudentList());

    // 検証
    Mockito.verify(repository, times(1)).search();
    Mockito.verify(repository, times(1)).searchStudentCourseList();
    Mockito.verify(converter, times(1)).convertStudentDetails(studentList, studentCourseList);
  }


  @Test
  void 受講生詳細検索_正常系テスト_リポジトリの処理が適切に呼び出せていること() {
    // 事前準備（Mockの設定）
    String studentId = "15";

    Student student = new Student();
    student.setStudentId(studentId);

    List<StudentCourse> studentCourseList = new ArrayList<>();

    Mockito.when(repository.searchStudent(studentId))
        .thenReturn(student);

    Mockito.when(repository.searchStudentCourse(studentId))
        .thenReturn(studentCourseList);

    // 実行
    StudentDetail actual = sut.searchStudent(studentId);

    // 検証
    Assertions.assertSame(student, actual.getStudent());
    Assertions.assertSame(studentCourseList, actual.getStudentCourseList());

    Mockito.verify(repository, times(1)).searchStudent(studentId);
    Mockito.verify(repository, times(1)).searchStudentCourse(studentId);
  }

  @Test
  void 受講生詳細の検索_異常系テスト_受講生情報が見つからず例外が発生すること() {
    String studentId = "789";

    Mockito.when(repository.searchStudent(studentId)).thenReturn(null);

    Assertions.assertThrows(NullPointerException.class, () -> sut.searchStudent(studentId));

    Mockito.verify(repository, times(1)).searchStudent(studentId);
    Mockito.verify(repository, times(0)).searchStudentCourse(Mockito.anyString());
  }


  @Test
  void 受講生詳細の登録_正常系テスト１_リポジトリの処理が適切に呼び出せていること() {
    // 事前準備
    Student student = new Student();
    student.setStudentId("15");

    StudentCourse studentCourse = new StudentCourse();

    List<StudentCourse> studentCourseList = new ArrayList<>();
    studentCourseList.add(studentCourse);

    StudentDetail studentDetail =
        new StudentDetail(student, studentCourseList);

    // 実行
    StudentDetail actual = sut.registerStudent(studentDetail);

    // 検証
    Assertions.assertSame(studentDetail, actual);

    Mockito.verify(repository, times(1)).registerStudent(student);
    Mockito.verify(repository, times(1))
        .registerStudentCourse(studentCourse);
  }

  @Test
  void 受講生詳細の登録_正常系テスト２_初期化処理がおこなわること() {
    // 事前準備
    String studentID = "999";
    Student student = new Student();
    student.setStudentId(studentID);
    StudentCourse studentCourse = new StudentCourse();

    sut.initStudentsCourse(studentCourse, student);

    assertEquals(studentID, studentCourse.getStudentId());
    assertEquals(LocalDateTime.now().getHour(), studentCourse.getStartDate().getHour());
    assertEquals(LocalDateTime.now().plusYears(1).getYear(), studentCourse.getEndDate().getYear());
  }


  @Test
  void 受講生詳細の登録_異常系テスト１_受講生情報の登録で例外が発生すること() {
    Student student = new Student();
    student.setStudentId("15");

    StudentCourse studentCourse = new StudentCourse();

    List<StudentCourse> studentCourseList = new ArrayList<>();studentCourseList.add(studentCourse);

    StudentDetail studentDetail = new StudentDetail(student, studentCourseList);

    Mockito.doThrow(new RuntimeException("受講生登録Error")).when(repository).registerStudent(student);

    Assertions.assertThrows(RuntimeException.class, () -> sut.registerStudent(studentDetail));

    Mockito.verify(repository, times(1)).registerStudent(student);
    Mockito.verify(repository, times(0)).registerStudentCourse(Mockito.any(StudentCourse.class));
  }

  @Test
  void 受講生詳細の登録_異常系テスト２_受講生コース情報の登録で例外が発生すること() {
    Student student = new Student();
    student.setStudentId("15");

    StudentCourse studentCourse = new StudentCourse();

    List<StudentCourse> studentCourseList = new ArrayList<>();
    studentCourseList.add(studentCourse);

    StudentDetail studentDetail = new StudentDetail(student, studentCourseList);

    Mockito.doThrow(new RuntimeException("受講生コース登録Error")).when(repository).registerStudentCourse(studentCourse);

    Assertions.assertThrows(RuntimeException.class, () -> sut.registerStudent(studentDetail));

    Mockito.verify(repository, times(1)).registerStudent(student);
    Mockito.verify(repository, times(1)).registerStudentCourse(studentCourse);
  }


  @Test
  void 受講生詳細の更新_正常系テスト_リポジトリの処理が適切に呼び出せていること() {
    // 事前準備
    Student student = new Student();
    student.setStudentId("15");

    StudentCourse studentCourse1 = new StudentCourse();
    StudentCourse studentCourse2 = new StudentCourse();

    List<StudentCourse> studentCourseList = new ArrayList<>();
    studentCourseList.add(studentCourse1);
    studentCourseList.add(studentCourse2);

    StudentDetail studentDetail =
        new StudentDetail(student, studentCourseList);

    // 実行
    sut.updateStudent(studentDetail);

    // 検証
    Mockito.verify(repository, times(1)).updateStudent(student);
    Mockito.verify(repository, times(1))
        .updateStudentCourse(studentCourse1);
    Mockito.verify(repository, times(1))
        .updateStudentCourse(studentCourse2);
  }

  @Test
  void 受講生詳細の更新_異常系テスト_受講生コース情報の更新で例外が発生すること() {
    Student student = new Student();
    student.setStudentId("15");

    StudentCourse studentCourse = new StudentCourse();

    List<StudentCourse> studentCourseList = new ArrayList<>();
    studentCourseList.add(studentCourse);

    StudentDetail studentDetail = new StudentDetail(student, studentCourseList);

    Mockito.doThrow(new RuntimeException("受講生コース更新Error")).when(repository).updateStudentCourse(studentCourse);

    Assertions.assertThrows(RuntimeException.class, () -> sut.updateStudent(studentDetail));

    Mockito.verify(repository, times(1)).updateStudent(student);
    Mockito.verify(repository, times(1)).updateStudentCourse(studentCourse);
  }
}