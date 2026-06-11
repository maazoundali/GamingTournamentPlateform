import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder, FormGroup,
  ReactiveFormsModule, Validators
} from '@angular/forms';
import { GameService } from '../../../core/services/game.service';
import { Game } from '../../../shared/models/game.model';
import { DialogService } from '../../../shared/components/confirm-dialog/dialog.service';
import { extractErrorMessage } from '../../../core/utils/error.utils';
import { LoadingSpinner } from '../../../shared/components/loading-spinner/loading-spinner.component';

@Component({
  selector: 'app-manage-games',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, LoadingSpinner],
  templateUrl: './manage-games.component.html',
  styleUrls: ['./manage-games.component.scss']
})
export class ManageGames implements OnInit {

  games: Game[]    = [];
  loading          = true;
  error            = '';
  actionMsg        = '';
  actionError      = '';

  showForm         = false;
  editingGame: Game | null = null;
  form: FormGroup;

  constructor(
    private gameService: GameService,
    private fb: FormBuilder,
    private dialogService: DialogService, 
    private cdr: ChangeDetectorRef
  ) {
    this.form = this.fb.group({
      name:        ['', [Validators.required, Validators.maxLength(100)]],
      genre:       ['', Validators.maxLength(50)],
      description: [''],
      coverUrl:    ['']
    });
  }

  ngOnInit(): void { this.load(); }

  load(): void {
    this.loading = true;
    this.gameService.getAll().subscribe({
      next: (g) => {
        this.games   = g;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.error   = extractErrorMessage(err, 'Failed to load games.');
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ── Open Create Form ───────────────────────────────────

  openCreate(): void {
    this.editingGame = null;
    this.form.reset();
    this.showForm = true;
  }

  // ── Open Edit Form ─────────────────────────────────────

  openEdit(game: Game): void {
    this.editingGame = game;
    this.form.patchValue({
      name:        game.name,
      genre:       game.genre,
      description: game.description,
      coverUrl:    game.coverUrl
    });
    this.showForm = true;
  }

  // ── Submit Form ────────────────────────────────────────

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }

    const request = this.form.value;

    if (this.editingGame) {
      this.gameService.update(this.editingGame.id, request).subscribe({
        next: () => {
          this.actionMsg = 'Game updated successfully!';
          this.closeForm();
          this.load();
        },
        error: (err) => {
          this.actionError = extractErrorMessage(err, 'Update failed.');
          this.cdr.detectChanges();
        }
      });
    } else {
      this.gameService.create(request).subscribe({
        next: () => {
          this.actionMsg = 'Game created successfully!';
          this.closeForm();
          this.load();
        },
        error: (err) => {
          this.actionError = extractErrorMessage(err, 'Create failed.');
          this.cdr.detectChanges();
        }
      });
    }
  }

  // ── Delete ─────────────────────────────────────────────

  // Replace deleteGame method
deleteGame(game: Game): void {
  this.dialogService.confirm({
    title: `Delete "${game.name}"?`,
    message: 'This game will be permanently deleted. Any tournaments using it cannot be deleted.',
    confirmLabel: 'Delete',
    cancelLabel: 'Cancel',
    type: 'danger'
  }).subscribe(confirmed => {
    if (!confirmed) return;

    this.gameService.delete(game.id).subscribe({
      next: () => {
        this.actionMsg = `"${game.name}" deleted.`;
        this.load();
      },
      error: (err) => {
        this.actionError = extractErrorMessage(err, 'Delete failed.');
        this.cdr.detectChanges();
      }
    });
  });
}

  closeForm(): void {
    this.showForm    = false;
    this.editingGame = null;
    this.form.reset();
    this.cdr.detectChanges();
  }

  clearMessages(): void {
    this.actionMsg   = '';
    this.actionError = '';
  }

  get name() { return this.form.get('name')!; }
}
