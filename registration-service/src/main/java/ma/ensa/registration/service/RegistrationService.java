package ma.ensa.registration.service;
import ma.ensa.registration.dto.*;
import ma.ensa.registration.entity.Registration;
import ma.ensa.registration.repository.RegistrationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class RegistrationService {
 private final RegistrationRepository repo;
 private final RestClient academic;
 public RegistrationService(RegistrationRepository r,RestClient a)
 {repo=r;academic=a;}
 public Registration register(RegistrationRequest r)
   {
     AcademicStudent student=getStudent(r.studentId());
     AcademicCourse course=getCourse(r.courseId());
  if(repo.existsByStudentIdAndCourseId(r.studentId(),r.courseId()))
   throw new ResponseStatusException(HttpStatus.CONFLICT,"ALREADY_REGISTERED");
  EligibilityResponse e;
  try {
       e=academic.get().uri("/api/academic/students/{s}/eligibility/{c}",r.studentId(),r.courseId())
    .retrieve().body(EligibilityResponse.class);
  }
  catch(RestClientException ex){
   throw unavailable(ex);
  }

  if(e==null || !e.eligible())
   throw new ResponseStatusException(HttpStatus.CONFLICT,"PREREQUISITE_NOT_MET: "+(e==null?"empty response":String.join("; ",e.details())));
  if(repo.countByCourseIdAndStatus(course.id(),"CONFIRMED")>=course.capacity())
   throw new ResponseStatusException(HttpStatus.CONFLICT,"COURSE_FULL");
  return repo.save(new Registration(student.id(),course.id()));
 }
 private AcademicStudent getStudent(Long id){
  try{
   return academic.get().uri("/api/academic/students/{id}",id).
           retrieve().body(AcademicStudent.class);
  }
  catch(HttpClientErrorException.NotFound ex)
  {throw new ResponseStatusException(HttpStatus.NOT_FOUND,"STUDENT_NOT_FOUND");
  }
  catch(RestClientException ex){throw unavailable(ex);}
 }
 private AcademicCourse getCourse(Long id){
  try{return academic.get().uri("/api/academic/courses/{id}",id)
          .retrieve().body(AcademicCourse.class);
  }
  catch(HttpClientErrorException.NotFound ex){
   throw new ResponseStatusException(HttpStatus.NOT_FOUND,"COURSE_NOT_FOUND");}
  catch(RestClientException ex){throw unavailable(ex);}
 }
 private ResponseStatusException unavailable(Exception ex){
  return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"ACADEMIC_SERVICE_UNAVAILABLE: "+ex.getMessage());
 }
 public List<Registration> all(){return repo.findAll();}
 public Registration one(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"REGISTRATION_NOT_FOUND"));}
 public void cancel(Long id){repo.delete(one(id));}
}
