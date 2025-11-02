import { Component } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { SharedModule } from './modules/shared/shared-module';
import { UserStorage } from './modules/auth/services/user-storage';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, SharedModule],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
  protected title = 'quizWeb';

  isUserLoggedIn: boolean = UserStorage.isUserLoggedIn();
  isAdminLoggedIn: boolean = UserStorage.isAdminLoggedIn();

  constructor(private router: Router){}

  ngOnInit(){
    this.router.events.subscribe(event=>{
      this.isUserLoggedIn = UserStorage.isUserLoggedIn();
      this.isAdminLoggedIn = UserStorage.isAdminLoggedIn();
    })
  }

  logout(){
    UserStorage.signOut();
    this.router.navigateByUrl('login');
  }
}
