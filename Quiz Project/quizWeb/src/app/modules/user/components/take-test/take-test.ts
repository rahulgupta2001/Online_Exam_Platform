// take‑test.ts
import {
  Component,
  OnInit,          // ✅ so we can implement OnInit
  OnDestroy
} from '@angular/core';
import { finalize } from 'rxjs/operators';  // ✅ correct import path
import { Subscription } from 'rxjs';

import { SharedModule }    from '../../../shared/shared-module';
import { Test }            from '../../services/test';
import { ActivatedRoute, Router } from '@angular/router';
import { NzMessageService }       from 'ng-zorro-antd/message';
import { UserStorage }           from '../../../auth/services/user-storage';

interface Question {
  id: number;
  questionText: string;
  optionA: string;
  optionB: string;
  optionC: string;
  optionD: string;
}

interface AnswerPayload {
  questionId: number;
  chosenOption: string;
}

@Component({
  selector: 'app-take-test',
  standalone: true,
  imports: [SharedModule],
  templateUrl: './take-test.html',
  /* 🔹 Angular looks for an array here */
  styleUrls: ['./take-test.scss']
})
export class TakeTest implements OnInit, OnDestroy {

  /* ───────────── State ───────────── */
  questions: Question[] = [];
  testId = 0;
  selectedAnswers: Record<number, string> = {};
  timeRemaining = 0;        // seconds
  submitting   = false;

  /* internals */
  private timerId?: ReturnType<typeof setInterval>;
  private sub = new Subscription();

  /* ───────────── DI ───────────── */
  constructor(
    private testService: Test,
    private route: ActivatedRoute,
    private message: NzMessageService,
    private router: Router
  ) {}

  /* ───────────── Init / Destroy ───────────── */

  ngOnInit(): void {
    this.sub.add(
      this.route.paramMap.subscribe(params => {
        const id = params.get('id');
        if (!id) {
          this.message.error('Missing test ID');
          return;
        }

        this.testId = +id;

        this.testService.getTestQuestions(this.testId).subscribe(res => {
          this.questions      = res.questions;
          this.timeRemaining  = (res.testDTO.time ?? 0) * 60; // minutes → seconds
          this.startTimer();
        });
      })
    );
  }

  ngOnDestroy(): void {
    this.clearTimer();
    this.sub.unsubscribe();
  }

  /* ───────────── Timer helpers ───────────── */

  private startTimer(): void {
    this.timerId = setInterval(() => {
      if (this.timeRemaining > 0) {
        this.timeRemaining--;
      } else {
        this.clearTimer();
        this.submitAnswers();
      }
    }, 1000);
  }

  private clearTimer(): void {
    if (this.timerId) {
      clearInterval(this.timerId);
      this.timerId = undefined;
    }
  }

  getFormattedTime(): string {
    const m = Math.floor(this.timeRemaining / 60);
    const s = this.timeRemaining % 60;
    return `${m}:${s < 10 ? '0' : ''}${s}`;
  }

  /* ───────────── Answer helpers ───────────── */

  onAnswerChange(qId: number, option: string): void {
    this.selectedAnswers[qId] = option;
  }

  allAnswered(): boolean {
    return Object.keys(this.selectedAnswers).length === this.questions.length;
  }

  /* ───────────── Submit ───────────── */

  submitAnswers(): void {
    if (this.submitting) { return; }
    this.submitting = true;
    this.clearTimer();                      // avoid double submit

    const answers: AnswerPayload[] = Object.entries(this.selectedAnswers).map(
      ([qId, option]) => ({
        questionId: +qId,
        chosenOption: option
      })
    );

    const payload = {
      testId: this.testId,
      userId: UserStorage.getUserId(),      // backend expects this
      answers
    };

    console.log('Submitting:', payload);

    this.testService.submitTest(payload).pipe(
      finalize(() => this.submitting = false)
    ).subscribe({
      next: () => {
        this.message.success('Test submitted!', { nzDuration: 4000 });
        this.router.navigateByUrl('/user/view-test-results');
      },
      error: err => {
        this.message.error(err?.error || 'Submission failed', { nzDuration: 5000 });
        console.error('Submit error:', err);
      }
    });
  }

  /* trackBy for *ngFor */
  trackByQid(_: number, q: Question): number {
    return q.id;
  }
}
