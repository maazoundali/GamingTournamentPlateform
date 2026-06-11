import {
  Component, OnInit, OnDestroy,
  ChangeDetectionStrategy, ChangeDetectorRef
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Chart } from 'chart.js/auto';
import { AdminService, AdminStats } from '../../../core/services/admin.service';
import { PlayerRanking } from '../../../shared/models/player.model';
import { LoadingSpinner } from '../../../shared/components/loading-spinner/loading-spinner.component';

// ── Design-system palette (mirrors CSS variables) ──────
const C = {
  cyan:   '#00f5ff',
  coral:  '#ff4d6d',
  gold:   '#ffd60a',
  purple: '#7b2fff',
  green:  '#00ff88',
  blue:   '#64b5f6',
  border: 'rgba(255,255,255,0.06)',
  text:   '#8b98a8',
};

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, LoadingSpinner],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Dashboard implements OnInit, OnDestroy {

  stats: AdminStats | null = null;
  leaderboard: PlayerRanking[] = [];
  loading = true;
  error   = '';

  // Animated display values (count up from 0)
  displayStats: AdminStats = {
    totalPlayers: 0, totalTournaments: 0, activeTournaments: 0,
    completedTournaments: 0, upcomingTournaments: 0,
    totalMatchesPlayed: 0, scheduledMatches: 0
  };

  private tournamentChart?: Chart;
  private leaderboardChart?: Chart;

  constructor(
    private adminService: AdminService,
    private cdr: ChangeDetectorRef
  ) {
    // Apply dark theme defaults once
    Chart.defaults.color       = C.text;
    Chart.defaults.borderColor = C.border;
  }

  ngOnInit(): void {
    this.loadStats();
    this.loadLeaderboard();
  }

  ngOnDestroy(): void {
    this.tournamentChart?.destroy();
    this.leaderboardChart?.destroy();
  }

  // ── Data loading ───────────────────────────────────────

  loadStats(): void {
    this.adminService.getStats().subscribe({
      next: (s) => {
        this.stats   = s;
        this.loading = false;
        this.cdr.markForCheck();
        this.animateCounters(s);
        setTimeout(() => this.buildTournamentChart(), 0);
      },
      error: () => {
        this.error   = 'Failed to load stats.';
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  loadLeaderboard(): void {
    this.adminService.getLeaderboard().subscribe({
      next: (l) => {
        this.leaderboard = l;
        this.cdr.markForCheck();
        // Only attempt to build if the canvas is already in the DOM
        // (i.e. stats loaded first). If stats arrive later,
        // buildTournamentChart() will call buildLeaderboardChart() itself.
        setTimeout(() => this.buildLeaderboardChart(), 0);
      }
    });
  }

  // ── Animated counters ─────────────────────────────────

  private animateCounters(target: AdminStats): void {
    const duration = 1200;
    const steps    = 40;
    const interval = duration / steps;
    const keys = Object.keys(target) as (keyof AdminStats)[];
    let step = 0;

    const timer = setInterval(() => {
      step++;
      const progress = step / steps;
      // Ease-out cubic
      const eased = 1 - Math.pow(1 - progress, 3);
      keys.forEach(k => {
        this.displayStats[k] = Math.round((target[k] as number) * eased);
      });
      this.cdr.markForCheck();
      if (step >= steps) clearInterval(timer);
    }, interval);
  }

  // ── Chart: Tournament Status Doughnut ─────────────────

  private buildTournamentChart(): void {
    const canvas = document.getElementById('tournamentChart') as HTMLCanvasElement;
    if (!canvas || !this.stats) return;

    this.tournamentChart?.destroy();

    const { upcomingTournaments, activeTournaments, completedTournaments } = this.stats;

    this.tournamentChart = new Chart(canvas, {
      type: 'doughnut',
      data: {
        labels: ['Upcoming', 'Active', 'Completed'],
        datasets: [{
          data: [upcomingTournaments, activeTournaments, completedTournaments],
          backgroundColor: [
            'rgba(100,181,246,0.85)',
            'rgba(255,77,109,0.85)',
            'rgba(0,255,136,0.85)',
          ],
          borderColor: [C.blue, C.coral, C.green],
          borderWidth: 2,
          hoverOffset: 8,
        }]
      },
      options: {
        cutout: '68%',
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: {
            position: 'bottom',
            labels: {
              padding: 20,
              usePointStyle: true,
              pointStyleWidth: 10,
              font: { size: 11 },
            }
          },
          tooltip: {
            backgroundColor: '#0d1117',
            borderColor: C.border,
            borderWidth: 1,
            titleColor: '#e8edf5',
            bodyColor: C.text,
            padding: 12,
          }
        }
      }
    });

    // Canvases are now in the DOM — render leaderboard chart
    // whether its data arrived before or after stats.
    this.buildLeaderboardChart();
  }

  // ── Chart: Top Players Horizontal Bar ─────────────────

  private buildLeaderboardChart(): void {
    const canvas = document.getElementById('leaderboardChart') as HTMLCanvasElement;
    if (!canvas || this.leaderboard.length === 0) return;

    this.leaderboardChart?.destroy();

    const top7 = this.leaderboard.slice(0, 7);
    const labels = top7.map(p => p.nickname);
    const points = top7.map(p => p.points);

    // Medal-aware bar colors
    const colors = top7.map((_, i) => {
      if (i === 0) return 'rgba(255,214,10,0.8)';
      if (i === 1) return 'rgba(176,190,197,0.8)';
      if (i === 2) return 'rgba(161,136,127,0.8)';
      return 'rgba(0,245,255,0.55)';
    });

    const borders = top7.map((_, i) => {
      if (i === 0) return C.gold;
      if (i === 1) return '#b0bec5';
      if (i === 2) return '#a1887f';
      return C.cyan;
    });

    this.leaderboardChart = new Chart(canvas, {
      type: 'bar',
      data: {
        labels,
        datasets: [{
          label: 'Points',
          data: points,
          backgroundColor: colors,
          borderColor: borders,
          borderWidth: 1,
          borderRadius: 4,
          borderSkipped: false,
        }]
      },
      options: {
        indexAxis: 'y',
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: false },
          tooltip: {
            backgroundColor: '#0d1117',
            borderColor: C.border,
            borderWidth: 1,
            titleColor: '#e8edf5',
            bodyColor: C.text,
            padding: 12,
            callbacks: {
              label: ctx => ` ${ctx.parsed.x} pts`
            }
          }
        },
        scales: {
          x: {
            grid: { color: C.border },
            ticks: { color: C.text, font: { size: 11 } },
            border: { color: 'transparent' },
          },
          y: {
            grid: { display: false },
            ticks: { color: '#e8edf5', font: { size: 12, weight: 'bold' } },
            border: { color: 'transparent' },
          }
        }
      }
    });
  }

  // ── Helpers ────────────────────────────────────────────

  getTournamentTotal(): number {
    if (!this.stats) return 0;
    return this.stats.upcomingTournaments
         + this.stats.activeTournaments
         + this.stats.completedTournaments;
  }
}
