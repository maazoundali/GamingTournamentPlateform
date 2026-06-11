import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PlayerService } from '../../../core/services/player.service';
import { Player } from '../../../shared/models/player.model';
import { DialogService } from '../../../shared/components/confirm-dialog/dialog.service';
import { AccountService } from '../../../core/services/account.service';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { extractErrorMessage } from '../../../core/utils/error.utils';
import { LoadingSpinner } from '../../../shared/components/loading-spinner/loading-spinner.component';

@Component({
  selector: 'app-manage-players',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, LoadingSpinner],
  templateUrl: './manage-players.component.html',
  styleUrls: ['./manage-players.component.scss']
})
export class ManagePlayers implements OnInit {

  players: Player[]         = [];
  filtered: Player[]        = [];
  loading                   = true;
  error                     = '';
  actionMsg                 = '';
  actionError               = '';
  search                    = '';
  resetForm: FormGroup;
  resetingPlayerId: number | null = null;
  resetingPlayerName = '';

  constructor(
  private playerService:  PlayerService,
  private accountService: AccountService,
  private dialogService:  DialogService,
  private fb:             FormBuilder,
  private cdr:            ChangeDetectorRef
) {
  this.resetForm = this.fb.group({
    newPassword: ['', [Validators.required, Validators.minLength(6)]]
  });
}

  ngOnInit(): void { this.load(); }

  load(): void {
    this.loading = true;
    this.playerService.getAll().subscribe({
      next: (p) => {
        this.players  = p;
        this.filtered = p;
        this.loading  = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error   = 'Failed to load players.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  onSearch(): void {
    const q = this.search.toLowerCase();
    this.filtered = this.players.filter(p =>
      p.nickname.toLowerCase().includes(q) ||
      p.username.toLowerCase().includes(q) ||
      p.email.toLowerCase().includes(q)
    );
  }

  deletePlayer(player: Player): void {
  this.dialogService.confirm({
    title: `Delete "${player.nickname}"?`,
    message: `@${player.username} will be permanently removed from the platform.`,
    confirmLabel: 'Delete Player',
    type: 'danger'
  }).subscribe(confirmed => {
    if (!confirmed) return;

    this.playerService.delete(player.id).subscribe({
      next: () => {
        this.actionMsg = `Player "${player.nickname}" deleted.`;
        this.load();
      },
      error: (err) => {
        this.actionError = extractErrorMessage(err, 'Delete failed.');
        this.cdr.detectChanges();
      }
    });
  });
}
openResetPassword(player: Player): void {
  this.resetingPlayerId   = player.id;
  this.resetingPlayerName = player.nickname;
  this.resetForm.reset();
  this.clearMessages();
}

closeResetForm(): void {
  this.resetingPlayerId   = null;
  this.resetingPlayerName = '';
  this.resetForm.reset();
}

submitResetPassword(): void {
  if (this.resetForm.invalid || !this.resetingPlayerId) return;

  this.accountService
    .resetPlayerPassword(this.resetingPlayerId, this.resetForm.value)
    .subscribe({
      next: () => {
        this.actionMsg = `Password reset for "${this.resetingPlayerName}".`;
        this.closeResetForm();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.actionError = extractErrorMessage(err, 'Reset failed.');
        this.cdr.detectChanges();
      }
    });
}

  clearMessages(): void {
    this.actionMsg   = '';
    this.actionError = '';
  }
}
