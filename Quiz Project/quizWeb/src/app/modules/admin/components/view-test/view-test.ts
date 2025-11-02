import { Component, OnDestroy, OnInit } from '@angular/core';
import { SharedModule } from '../../../shared/shared-module';
import { Admin } from '../../services/admin';
import { ActivatedRoute, ParamMap } from '@angular/router';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-view-test',
  imports: [SharedModule],
  templateUrl: './view-test.html',
  styleUrls: ['./view-test.scss']   // <-- corrected here: 'styleUrls' plural and array
})
export class ViewTest implements OnInit, OnDestroy {

  questions: any[] = [];
  testId: number | null = null;
  routeSub: Subscription | null = null;

  constructor(
    private adminService: Admin,
    private activatedRoute: ActivatedRoute
  ) {}

  ngOnInit() {
    this.routeSub = this.activatedRoute.paramMap.subscribe((params: ParamMap) => {
      const idParam = params.get('id');
      this.testId = idParam ? +idParam : null;

      if (this.testId !== null) {
        this.loadTestQuestions(this.testId);
      } else {
        console.error('Invalid test ID');
      }
    });
  }

  loadTestQuestions(testId: number) {
    this.adminService.getTestQuestions(testId).subscribe({
      next: (res: any) => {
        this.questions = res.questions;
        console.log('Test questions:', this.questions);
      },
      error: (err) => {
        console.error('Failed to load test questions', err);
      }
    });
  }

  ngOnDestroy() {
    if (this.routeSub) {
      this.routeSub.unsubscribe();
    }
  }
}
