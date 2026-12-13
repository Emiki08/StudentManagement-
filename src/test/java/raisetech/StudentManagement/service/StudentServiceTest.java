package raisetech.StudentManagement.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import raisetech.StudentManagement.data.ApplicationStatus;
import raisetech.StudentManagement.data.Student;
import raisetech.StudentManagement.data.StudentCourse;
import raisetech.StudentManagement.domain.StudentDetail;
import raisetech.StudentManagement.repository.StudentRepository;
import raisetech.StudentManagement.repository.ApplicationStatusRepository;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.ArgumentCaptor;


@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

  @Mock
  private StudentRepository repository;

  @Mock
  private StudentConverter converter;

  @Mock
  private ApplicationStatusRepository applicationStatusRepository;

  private StudentService sut;

  @BeforeEach
  void before() {
    sut = new StudentService(repository, converter, applicationStatusRepository);
  }

  @Test
  void 受講生詳細の一覧検索_リポジトリとコンバーターの処理が適切に呼び出せていること() {
    List<Student> studentList = new ArrayList<>();
    List<StudentCourse> studentCourseList = new ArrayList<>();
    when(repository.search()).thenReturn(studentList);
    when(repository.searchStudentCourseList()).thenReturn(studentCourseList);

    List<StudentDetail> actual = sut.searchStudentList();

    verify(repository, times(1)).search();
    verify(repository, times(1)).searchStudentCourseList();
    verify(converter, times(1)).convertStudentDetails(studentList, studentCourseList);
  }


  @Test
  void 受講生詳細の検索_リポジトリの処理が適切に呼び出せていること() {

    // 事前準備
    int id = 1;
    Student student = new Student();
    List<StudentCourse> studentCourseList = new ArrayList<>();

    when(repository.searchStudent(id)).thenReturn(student);
    when(repository.searchStudentCourse(id)).thenReturn(studentCourseList);

    // 実行
    StudentDetail actual = sut.searchStudent(id);

    // 検証
    verify(repository, times(1)).searchStudent(id);
    verify(repository, times(1)).searchStudentCourse(id);
  }


  @Test
  void 受講生登録_リポジトリの処理が適切に呼び出せていること() {

    // 事前準備
    Student student = new Student();
    StudentCourse studentCourse = new StudentCourse();
    List<StudentCourse> studentCourseList = new ArrayList<>();
    studentCourseList.add(studentCourse);

    StudentDetail studentDetail = new StudentDetail(student, studentCourseList);

    // 実行
    StudentDetail actual = sut.registerStudent(studentDetail);

    // 検証
    verify(repository, times(1)).registerStudent(student);
    verify(repository, times(1)).registerStudentCourse(studentCourse);
  }

  @Test
  void 受講生詳細の登録_初期化処理が行われていること() {

    // 事前準備
    int id = 999;

    Student student = new Student();
    student.setId(id);

    StudentCourse studentCourse = new StudentCourse();
    List<StudentCourse> studentCourseList = new ArrayList<>();
    studentCourseList.add(studentCourse);

    StudentDetail studentDetail = new StudentDetail(student, studentCourseList);

    // 実行
    sut.registerStudent(studentDetail);

    // 検証
    assertEquals(id, studentCourse.getStudentId());
    assertEquals(LocalDateTime.now().getHour(),
        studentCourse.getCourseStartAt().getHour());
    assertEquals(LocalDateTime.now().plusYears(1).getYear(),
        studentCourse.getCourseEndAt().getYear());
  }


  @Test
  void 受講生更新_リポジトリの処理が適切に呼び出せていること() {

    // 事前準備
    Student student = new Student();
    StudentCourse studentCourse = new StudentCourse();
    List<StudentCourse> studentCourseList = new ArrayList<>();
    studentCourseList.add(studentCourse);

    StudentDetail studentDetail = new StudentDetail(student, studentCourseList);

    // 実行
    sut.updateStudent(studentDetail);

    // 検証
    verify(repository, times(1)).updateStudent(student);
    verify(repository, times(1)).updateStudentCourse(studentCourse);
  }
  @Test
  void 受講生登録_申込状況が仮申込で登録されること() {

    // 事前準備
    Student student = new Student();
    StudentCourse studentCourse = new StudentCourse();

    List<StudentCourse> studentCourseList = new ArrayList<>();
    studentCourseList.add(studentCourse);

    StudentDetail studentDetail = new StudentDetail(student, studentCourseList);

    // コース登録時に自動採番されたIDを模擬する
    Mockito.doAnswer(invocation -> {
      StudentCourse registeredCourse = invocation.getArgument(0);
      registeredCourse.setId(123);
      return null;
    }).when(repository).registerStudentCourse(any(StudentCourse.class));

    // 実行
    sut.registerStudent(studentDetail);

    // 検証
    ArgumentCaptor<ApplicationStatus> captor =
        ArgumentCaptor.forClass(ApplicationStatus.class);

    verify(applicationStatusRepository, times(1))
        .registerApplicationStatus(captor.capture());

    ApplicationStatus actual = captor.getValue();

    assertEquals("仮申込", actual.getApplicationStatus());
    assertEquals(123, actual.getStudentCourseId());
  }
}
