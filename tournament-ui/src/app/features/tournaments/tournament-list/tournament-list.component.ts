import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TournamentService } from '../../../core/services/tournament.service';
import { AuthService } from '../../../core/services/auth.service';
import { Tournament, TournamentStatus } from '../../../shared/models/tournament.model';
import { SkeletonCardComponent } from '../../../shared/components/skeleton-card/skeleton-card.component';

@Component({
  selector: 'app-tournament-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule, SkeletonCardComponent],
  templateUrl: './tournament-list.component.html',
  styleUrls: ['./tournament-list.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class TournamentList implements OnInit {

  tournaments: Tournament[] = [];
  filtered: Tournament[]    = [];
  loading   = true;
  error     = '';
  search    = '';
  selectedStatus: TournamentStatus | 'ALL' = 'ALL';

  statuses: (TournamentStatus | 'ALL')[] = [
    'ALL', 'UPCOMING', 'ONGOING', 'COMPLETED', 'CANCELLED'
  ];

  constructor(
    private tournamentService: TournamentService,
    public  authService: AuthService,
    private cdr: ChangeDetectorRef        // ← added
  ) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.tournamentService.getAll().subscribe({
      next: (data) => {
        this.tournaments = data;
        this.applyFilters();
        this.loading = false;
        this.cdr.markForCheck();         // ← force UI update
      },
      error: () => {
        this.error   = 'Failed to load tournaments.';
        this.loading = false;
        this.cdr.markForCheck();         // ← force UI update
      }
    });
  }

  applyFilters(): void {
    this.filtered = this.tournaments.filter(t => {
      const matchesSearch =
        t.name.toLowerCase().includes(this.search.toLowerCase()) ||
        t.gameName.toLowerCase().includes(this.search.toLowerCase());

      const matchesStatus =
        this.selectedStatus === 'ALL' ||
        t.status === this.selectedStatus;

      return matchesSearch && matchesStatus;
    });
  }

  onSearch(): void       { this.applyFilters(); }
  onStatusChange(): void { this.applyFilters(); }

  getStatusClass(status: TournamentStatus): string {
    return {
      UPCOMING:  'badge-upcoming',
      ONGOING:   'badge-ongoing',
      COMPLETED: 'badge-completed',
      CANCELLED: 'badge-cancelled'
    }[status] ?? '';
  }

  getStatusIcon(status: TournamentStatus): string {
    return {
      UPCOMING:  'schedule',
      ONGOING:   'local_fire_department',
      COMPLETED: 'check_circle',
      CANCELLED: 'cancel'
    }[status] ?? '';
  }

  getFormatLabel(format: string): string {
    return {
      SOLO:  'Solo',
      DUO:   'Duo',
      TRIO:  'Trio',
      SQUAD: 'Squad'
    }[format] ?? format;
  }
}