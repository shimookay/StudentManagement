package raisetech.StudentManagement.converter;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import raisetech.StudentManagement.controller.converter.StudentConverter;
import raisetech.StudentManagement.data.Student;
import raisetech.StudentManagement.data.StudentCourse;
import raisetech.StudentManagement.domain.StudentDetail;

class StudentConverterTest {

  private StudentConverter sut;

  @BeforeEach
  void before() {
    sut = new StudentConverter();
  }


  @Test
  void 受講生詳細の変換_正常系テスト1_受講生とコース情報が正しく紐付いていること() {

    // 事前準備
    Student student = new Student();
    student.setStudentId("14");
    student.setName("ShinjikeKouji");

    List<Student> studentList = new ArrayList<>();
    studentList.add(student);

    StudentCourse studentCourse = new StudentCourse();
    studentCourse.setStudentId("14");
    studentCourse.setCourseName("Java基礎");

    List<StudentCourse> studentCourseList = new ArrayList<>();
    studentCourseList.add(studentCourse);

    // 実行
    List<StudentDetail> actual =
        sut.convertStudentDetails(studentList, studentCourseList);

    // 検証
    assertEquals(1, actual.size());
    assertSame(student, actual.get(0).getStudent());
    assertEquals(1, actual.get(0).getStudentCourseList().size());
    assertSame(studentCourse, actual.get(0).getStudentCourseList().get(0));
  }


  @Test
  void 受講生詳細の変換_正常系テスト2_1人の受講生に複数のコース情報が紐付いていること() {

    // 事前準備
    Student student = new Student();
    student.setStudentId("4");
    student.setName("TanakaHanako");

    List<Student> studentList = new ArrayList<>();
    studentList.add(student);

    StudentCourse studentCourse1 = new StudentCourse();
    studentCourse1.setStudentId("4");
    studentCourse1.setCourseName("Java基礎");

    StudentCourse studentCourse2 = new StudentCourse();
    studentCourse2.setStudentId("4");
    studentCourse2.setCourseName("マーケティング");

    List<StudentCourse> studentCourseList = new ArrayList<>();
    studentCourseList.add(studentCourse1);
    studentCourseList.add(studentCourse2);

    // 実行
    List<StudentDetail> actual =
        sut.convertStudentDetails(studentList, studentCourseList);

    // 検証
    assertEquals(1, actual.size());
    assertSame(student, actual.get(0).getStudent());
    assertEquals(2, actual.get(0).getStudentCourseList().size());
    assertSame(studentCourse1, actual.get(0).getStudentCourseList().get(0));
    assertSame(studentCourse2, actual.get(0).getStudentCourseList().get(1));
  }


  @Test
  void 受講生詳細の変換_正常系テスト3_複数の受講生にそれぞれのコース情報が紐付いていること() {

    // 事前準備
    Student student1 = new Student();
    student1.setStudentId("13");
    student1.setName("EnamiKouji");

    Student student2 = new Student();
    student2.setStudentId("14");
    student2.setName("ShinjikeKouji");

    List<Student> studentList = new ArrayList<>();
    studentList.add(student1);
    studentList.add(student2);

    StudentCourse studentCourse1 = new StudentCourse();
    studentCourse1.setStudentId("13");
    studentCourse1.setCourseName("AWS基礎");

    StudentCourse studentCourse2 = new StudentCourse();
    studentCourse2.setStudentId("14");
    studentCourse2.setCourseName("Java基礎");

    List<StudentCourse> studentCourseList = new ArrayList<>();
    studentCourseList.add(studentCourse1);
    studentCourseList.add(studentCourse2);

    // 実行
    List<StudentDetail> actual =
        sut.convertStudentDetails(studentList, studentCourseList);

    // 検証
    assertEquals(2, actual.size());

    // EnamiKouji さんの検証
    assertSame(student1, actual.get(0).getStudent());
    assertEquals(1, actual.get(0).getStudentCourseList().size());
    assertSame(studentCourse1, actual.get(0).getStudentCourseList().get(0));

    // ShinjikeKouji さんの検証
    assertSame(student2, actual.get(1).getStudent());
    assertEquals(1, actual.get(1).getStudentCourseList().size());
    assertSame(studentCourse2, actual.get(1).getStudentCourseList().get(0));
  }


  @Test
  void 受講生詳細の変換_正常系テスト4_紐付くコース情報が存在しない場合は空のリストになること() {

    // 事前準備
    Student student = new Student();
    student.setStudentId("15");
    student.setName("CapliCorn");

    List<Student> studentList = new ArrayList<>();
    studentList.add(student);

    List<StudentCourse> studentCourseList = new ArrayList<>();

    // 実行
    List<StudentDetail> actual =
        sut.convertStudentDetails(studentList, studentCourseList);

    // 検証
    assertEquals(1, actual.size());
    assertSame(student, actual.get(0).getStudent());
    assertNotNull(actual.get(0).getStudentCourseList());
    assertTrue(actual.get(0).getStudentCourseList().isEmpty());
  }


  @Test
  void 受講生詳細の変換_正常系テスト5_受講生一覧が空の場合は空のリストになること() {

    // 事前準備
    List<Student> studentList = new ArrayList<>();

    StudentCourse studentCourse = new StudentCourse();
    studentCourse.setStudentId("15");
    studentCourse.setCourseName("Java基礎");

    List<StudentCourse> studentCourseList = new ArrayList<>();
    studentCourseList.add(studentCourse);

    // 実行
    List<StudentDetail> actual =
        sut.convertStudentDetails(studentList, studentCourseList);

    // 検証
    assertNotNull(actual);
    assertTrue(actual.isEmpty());
  }
}
