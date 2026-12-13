package  raisetech.StudentManagement.service;

import raisetech.StudentManagement.data.ApplicationStatus;
import raisetech.StudentManagement.repository.ApplicationStatusRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import raisetech.StudentManagement.controller.converter.StudentConverter;
import raisetech.StudentManagement.data.Student;
import raisetech.StudentManagement.data.StudentCourse;
import raisetech.StudentManagement.domain.StudentDetail;
import raisetech.StudentManagement.repository.StudentRepository;



/**
 * 受講生情報を取り扱うサービスです。
 * 受講生の検索や登録・更新処理を行います。
 */
@Service
public class StudentService {

  private StudentRepository repository;
  private StudentConverter converter;
  private ApplicationStatusRepository applicationStatusRepository;

  @Autowired
  public StudentService(StudentRepository repository, StudentConverter converter,
      ApplicationStatusRepository applicationStatusRepository) {
    this.repository = repository;
    this.converter = converter;
    this.applicationStatusRepository = applicationStatusRepository;
  }

  /**
   * 受講生詳細の一覧検索です。
   * 全体検索を行うので、条件指定は行いません
   *
   * @return 受講生詳細一覧（全件）
   */
  public List<StudentDetail> searchStudentList() {
    List<Student> studentList = repository.search();
    List<StudentCourse> studentCourseList = repository.searchStudentCourseList();
    return converter.convertStudentDetails(studentList, studentCourseList);
  }
  public List<StudentCourse> searchStudentCourseList() {
    return repository.searchStudentCourseList();
  }

  /**
   * 受講生詳細の登録を行います。
   * 受講生と受講生コース情報を個別に登録し、受講生コース情報には受講生情報を紐づける値やコース開始時、コース終了時を認定します。
   *
   *
   * @param studentDetail 受講生詳細
   * @return 登録情報を付与した受講生詳細
   */
  @Transactional
  public StudentDetail registerStudent(StudentDetail studentDetail) {
    Student student = studentDetail.getStudent();
    repository.registerStudent(student);

    studentDetail.getStudentCourseList().forEach(studentCourse -> {
      initStudentsCourse(studentCourse, student);
      repository.registerStudentCourse(studentCourse);

      ApplicationStatus applicationStatus = new ApplicationStatus();
      applicationStatus.setStudentCourseId(studentCourse.getId());
      applicationStatus.setApplicationStatus("仮申込");

      applicationStatusRepository.registerApplicationStatus(applicationStatus);

    });
    return  studentDetail;
  }

  /**
   *受講生コース情報を登録する際の初期情報を設定する。
   *
   * @param studentCourse　受講生コース情報
   * @param student　受講生
   */
  private void initStudentsCourse(StudentCourse studentCourse, Student student) {
    LocalDateTime now = LocalDateTime.now();

    studentCourse.setStudentId(student.getId());
    studentCourse.setCourseStartAt(now);
    studentCourse.setCourseEndAt(now.plusYears(1));
  }

  /**
   * 受講生詳細の更新を行います。　受講生と受講生コース情報をそれぞれ更新します。
   *
   * @param studentDetail　受講生詳細
   */

  @Transactional
  public void updateStudent(StudentDetail studentDetail) {
    repository.updateStudent(studentDetail.getStudent());

    studentDetail.getStudentCourseList().forEach(studentCourse -> repository.updateStudentCourse(studentCourse));
  }

  /**
   * 受講生詳細検索です。
   * IDに基づく受講生情報を取得したあと、その受講生に紐づく受講生コース情報を取得して設定します。
   *
   * @param id　受講生ID
   * @return 受講生詳細
   */
  public StudentDetail searchStudent(int id) {
    Student student = repository.searchStudent(id);
    List<StudentCourse> studentCourse = repository.searchStudentCourse(id);
    return new StudentDetail(student,studentCourse);
  }


}