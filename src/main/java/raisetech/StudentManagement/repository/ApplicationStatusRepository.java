package raisetech.StudentManagement.repository;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import raisetech.StudentManagement.data.ApplicationStatus;

/**
 * 受講生コースの申込状況を管理するRepositoryです。
 */
@Mapper
public interface ApplicationStatusRepository {

  /**
   * 申込状況の全件検索を行います。
   *
   * @return 申込状況一覧
   */
  List<ApplicationStatus> searchApplicationStatusList();

  /**
   * 申込状況を新規登録します。
   *
   * @param applicationStatus 申込状況
   */
  void registerApplicationStatus(ApplicationStatus applicationStatus);

  /**
   * 申込状況を更新します。
   *
   * @param applicationStatus 申込状況
   */
  void updateApplicationStatus(ApplicationStatus applicationStatus);
}