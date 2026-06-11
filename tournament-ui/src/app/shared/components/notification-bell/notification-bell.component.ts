import {
  Component, OnInit, ChangeDetectionStrategy,
  ChangeDetectorRef, DestroyRef, inject
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { interval, switchMap, startWith, combineLatest } from 'rxjs';
import { TeamService } from '../../../core/services/team.service';
import { AppNotificationsService } from '../../../core/services/app-notifications.service';
import { AuthService } from '../../../core/services/auth.service';
import { Team } from '../../models/team.model';
import { AppNotification } from '../../models/notification.model';

@Component({
  selector: 'app-notification-bell',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './notification-bell.component.html',
  styleUrls: ['./notification-bell.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class NotificationBellComponent implements OnInit {

  invitations: Team[]              = [];
  generalNotifs: AppNotification[] = [];
  open = false;

  get totalCount(): number {
    return this.invitations.length + this.generalNotifs.length;
  }

  private destroyRef = inject(DestroyRef);

  constructor(
    private teamService: TeamService,
    private appNotifService: AppNotificationsService,
    public  authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    if (!this.authService.isPlayer()) return;

    // Poll both sources every 30 s
    interval(30_000).pipe(
      startWith(0),
      switchMap(() => combineLatest([
        this.teamService.getMyInvitations(),
        this.appNotifService.getUnread()
      ])),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(([invitations, notifs]) => {
      this.invitations   = invitations;
      this.generalNotifs = notifs;
      this.cdr.markForCheck();
    });
  }

  toggle(): void {
    this.open = !this.open;
    if (this.open && this.generalNotifs.length > 0) {
      this.appNotifService.markAllRead().subscribe(() => {
        this.generalNotifs = [];
        this.cdr.markForCheck();
      });
    }
    this.cdr.markForCheck();
  }

  close(): void {
    this.open = false;
    this.cdr.markForCheck();
  }

  accept(teamId: number): void {
    this.teamService.acceptInvitation(teamId).subscribe({
      next: () => {
        this.teamService.invitationsChanged$.next();
        this.refreshData();
      },
      error: () => this.refreshData()
    });
  }

  decline(teamId: number): void {
    this.teamService.declineInvitation(teamId).subscribe({
      next: () => {
        this.teamService.invitationsChanged$.next();
        this.refreshData();
      },
      error: () => this.refreshData()
    });
  }

  private refreshData(): void {
    combineLatest([
      this.teamService.getMyInvitations(),
      this.appNotifService.getUnread()
    ]).subscribe(([invitations, notifs]) => {
      this.invitations   = invitations;
      this.generalNotifs = notifs;
      this.cdr.markForCheck();
    });
  }
}
