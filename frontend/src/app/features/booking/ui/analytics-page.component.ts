import { Component, Input, OnChanges } from '@angular/core';
import { AnalyticsGroup, AnalyticsOverview } from '../data-access/cinema.models';

interface PieChartView {
  label: string;
  heldSeats: number;
  paidSeats: number;
  availableSeats: number;
  totalSeats: number;
  occupiedPercent: number;
  style: string;
}

@Component({
  selector: 'app-analytics-page',
  templateUrl: './analytics-page.component.html',
  styleUrl: './analytics-page.component.scss',
})
export class AnalyticsPageComponent implements OnChanges {
  @Input() analytics: AnalyticsOverview | null = null;
  @Input({ required: true }) byUser: AnalyticsGroup[] = [];
  @Input({ required: true }) formatDate: (value: string) => string = (value) => value;
  @Input({ required: true }) occupancyPercent: (totalSeats: number, heldSeats: number, paidSeats: number) => number =
    () => 0;

  protected overviewPie: PieChartView | null = null;
  protected moviePies: PieChartView[] = [];
  protected auditoriumPies: PieChartView[] = [];

  ngOnChanges() {
    this.overviewPie = this.analytics
      ? this.toPieChart('Ocupación general', this.analytics.totalSeats, this.analytics.heldSeats, this.analytics.paidSeats)
      : null;
    this.moviePies = this.analytics?.byMovie.map((group) => this.groupToPie(group)) ?? [];
    this.auditoriumPies = this.analytics?.byAuditorium.map((group) => this.groupToPie(group)) ?? [];
  }

  private groupToPie(group: AnalyticsGroup) {
    return this.toPieChart(group.label, group.totalSeats, group.heldSeats, group.paidSeats);
  }

  private toPieChart(label: string, totalSeats: number, heldSeats: number, paidSeats: number): PieChartView {
    const safeTotal = Math.max(totalSeats, 0);
    const safeHeld = Math.max(heldSeats, 0);
    const safePaid = Math.max(paidSeats, 0);
    const availableSeats = Math.max(safeTotal - safeHeld - safePaid, 0);
    const heldDegrees = safeTotal === 0 ? 0 : (safeHeld / safeTotal) * 360;
    const paidDegrees = safeTotal === 0 ? 0 : (safePaid / safeTotal) * 360;
    return {
      label,
      heldSeats: safeHeld,
      paidSeats: safePaid,
      availableSeats,
      totalSeats: safeTotal,
      occupiedPercent: this.occupancyPercent(safeTotal, safeHeld, safePaid),
      style: `conic-gradient(var(--color-warning-border) 0deg ${heldDegrees}deg, var(--color-action) ${heldDegrees}deg ${heldDegrees + paidDegrees}deg, var(--color-page) ${heldDegrees + paidDegrees}deg 360deg)`,
    };
  }
}
