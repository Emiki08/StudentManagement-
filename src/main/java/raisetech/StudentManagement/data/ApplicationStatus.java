package raisetech.StudentManagement.data;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Schema(description = "受講生コースの申込状況")
@Getter
@Setter
public class ApplicationStatus {

  private int id;
  private int studentCourseId;
  private String applicationStatus;
}