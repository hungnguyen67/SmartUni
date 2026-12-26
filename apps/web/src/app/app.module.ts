import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { ReactiveFormsModule, FormsModule } from '@angular/forms';
import { RouterModule, Routes } from '@angular/router';
import { CommonModule } from '@angular/common';

import { AppComponent } from './app.component';

import { LoginPasswordComponent } from './features/auth/login-password/login-password.component';
import { DashboardComponent } from './features/admin/dashboard/dashboard.component';
import { DashboardLayoutComponent } from './shared/layouts/dashboard-layout/dashboard-layout.component';
import { UserLayoutComponent } from './shared/layouts/user-layout/user-layout.component';
import { UsersComponent } from './features/admin/users/users.component';
import { SemestersComponent } from './features/admin/semesters/semesters.component';
import { ForgotPasswordComponent } from './features/auth/forgot-password/forgot-password.component';
import { ResetPasswordComponent } from './features/auth/reset-password/reset-password.component';
import { FlashMessageComponent } from './shared/components/flash-message/flash-message.component';
import { ChangePasswordComponent } from './features/auth/change-password/change-password.component';
import { PasswordChecklistComponent } from './shared/components/password-checklist/password-checklist.component';
import { ScheduleComponent } from './features/admin/schedule/schedule.component';
import { MiniCalendarComponent } from './shared/components/mini-calendar/mini-calendar.component';
import { ProgramsComponent } from './features/admin/programs/programs.component';
import { LecturersComponent } from './features/admin/lecturers/lecturers.component';
import { StudentsComponent } from './features/admin/students/students.component';
import { AuthGuard } from './core/auth/auth.guard';
import { AuthInterceptor } from './core/auth/auth.interceptor';
import { CurriculumComponent } from './features/student/curriculum/curriculum.component';
import { RegistrationComponent } from './features/student/registration/registration.component';
import { PasswordInputComponent } from './shared/components/password-input/password-input.component';
import { CourseClassesComponent } from './features/admin/course-classes/course-classes.component';
import { CurriculumsComponent } from './features/admin/curriculums/curriculums.component';
import { AdministrativeClassesComponent } from './features/admin/administrative-classes/administrative-classes.component';
import { FacultiesComponent } from './features/admin/faculties/faculties.component';
import { SubjectsComponent } from './features/admin/subjects/subjects.component';
import { UserScheduleComponent } from './features/student/schedule/schedule.component';
import { CourseClassComponent } from './features/student/course-class/course-class.component';
import { AdministrativeClassComponent } from './features/student/administrative-class/administrative-class.component';
import { ExamScheduleComponent } from './features/admin/exam-schedule/exam-schedule.component';
import { UserExamScheduleComponent } from './features/student/exam-schedule/exam-schedule.component';
import { GradesComponent } from './features/student/grades/grades.component';

const routes: Routes = [
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'login', component: LoginPasswordComponent },
  { path: 'forgot-password', component: ForgotPasswordComponent },
  { path: 'reset-password', component: ResetPasswordComponent },
  {
    path: 'home',
    component: UserLayoutComponent,
    canActivate: [AuthGuard],
    children: [
      { path: '', redirectTo: 'schedule', pathMatch: 'full' },
      { path: 'curriculum', component: CurriculumComponent, canActivate: [AuthGuard], data: { role: 'STUDENT' } },
      { path: 'register-course', component: RegistrationComponent, canActivate: [AuthGuard], data: { role: 'STUDENT' } },
      { path: 'grades', component: GradesComponent, canActivate: [AuthGuard], data: { role: 'STUDENT' } },
      { path: 'schedule', component: UserScheduleComponent, canActivate: [AuthGuard] },
      { path: 'course-classes', component: CourseClassComponent, canActivate: [AuthGuard], data: { role: 'LECTURER' } },
      { path: 'administrative-classes', component: AdministrativeClassComponent, canActivate: [AuthGuard], data: { role: 'LECTURER' } },
      { path: 'exams', component: UserExamScheduleComponent, canActivate: [AuthGuard] }
    ]
  },
  {
    path: 'dashboard',
    component: DashboardLayoutComponent,
    canActivate: [AuthGuard],
    data: { role: 'ADMIN' },
    children: [
      { path: '', component: DashboardComponent },
      { path: 'users', component: UsersComponent },
      { path: 'semesters', component: SemestersComponent },
      { path: 'programs', component: ProgramsComponent },
      { path: 'training-programs', component: CurriculumsComponent },
      { path: 'knowledge-blocks', component: DashboardComponent },
      { path: 'administrative-classes', component: AdministrativeClassesComponent },
      { path: 'faculties', component: FacultiesComponent },
      { path: 'lecturers', component: LecturersComponent },
      { path: 'students', component: StudentsComponent },
      { path: 'subjects', component: SubjectsComponent },
      { path: 'sections', component: CourseClassesComponent },
      { path: 'schedules', component: ScheduleComponent },
      { path: 'exams', component: ExamScheduleComponent },
      { path: 'grades', component: DashboardComponent },
      { path: 'reports', component: DashboardComponent },
      { path: 'notifications', component: DashboardComponent }
    ]
  },
  { path: 'change-password', component: ChangePasswordComponent, canActivate: [AuthGuard] },
  { path: 'oauth2/redirect', component: LoginPasswordComponent },
  { path: '**', redirectTo: '' }
];

@NgModule({
  declarations: [
    AppComponent,

    LoginPasswordComponent,
    DashboardComponent,
    DashboardLayoutComponent,
    UserLayoutComponent,
    UsersComponent,
    SemestersComponent,
    CourseClassesComponent,
    CurriculumsComponent,
    AdministrativeClassesComponent,
    ForgotPasswordComponent,
    ResetPasswordComponent,
    ChangePasswordComponent,
    ScheduleComponent,
    MiniCalendarComponent,
    ProgramsComponent,
    LecturersComponent,
    StudentsComponent,
    FacultiesComponent,
    SubjectsComponent,
    FlashMessageComponent,
    PasswordChecklistComponent,
    PasswordInputComponent,
    CurriculumComponent,
    RegistrationComponent,
    UserScheduleComponent,
    CourseClassComponent,
    AdministrativeClassComponent,
    ExamScheduleComponent,
    UserExamScheduleComponent,
    GradesComponent
  ],
  imports: [
    BrowserModule,
    CommonModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule,
    RouterModule.forRoot(routes)
  ],
  providers: [
    { provide: HTTP_INTERCEPTORS, useClass: AuthInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
