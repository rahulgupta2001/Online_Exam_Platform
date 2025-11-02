import { Component } from '@angular/core';
import { SharedModule } from '../../../shared/shared-module';
import { NzNotificationService } from 'ng-zorro-antd/notification';
import { Admin } from '../../services/admin';

@Component({
  selector: 'app-dashboard',
  imports: [SharedModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class Dashboard {


  tests = [];

  constructor(private notification: NzNotificationService,
    private testService: Admin
  ){}

  ngOnInit(){
    this.getAllTests();
  }

  getAllTests(){
    this.testService.getAllTest().subscribe(res=>{
      this.tests = res;
    },error=>{
      this.notification
      .error(
        'ERROR',
        `Somemthing Went Wrong. Try Again`,
        { nzDuration: 5000 }
      )
    })
  }

  getFormattedTime(time): string{
    const minutes = Math.floor(time/60);
    const seconds = time % 60;
    return `${minutes} minutes ${seconds} seconds`;
  }
}
