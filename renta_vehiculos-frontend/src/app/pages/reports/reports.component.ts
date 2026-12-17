import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ConditionStatus, VehicleStatus } from '../../core/enums/model.enum';
import { extractErrorMessage } from '../../core/models/error.model';
import { ActiveRentalsReportResponse, RentalsReportResponse, VehicleAvailabilityReportResponse } from '../../core/models/report.model';
import { ReportService } from '../../core/services/report.service';

type ReportTab = 'rentals' | 'active' | 'availability';

@Component({
  selector: 'app-reports',
  imports: [FormsModule, DecimalPipe],
  templateUrl: './reports.component.html',
})
export class ReportsComponent implements OnInit {
  private reportService = inject(ReportService);

  activeTab = signal<ReportTab>('rentals');
  loading = signal(false);
  errorMessage = signal('');

  fromDate = '';
  toDate = '';

  rentalsReport = signal<RentalsReportResponse | null>(null);
  activeRentalsReport = signal<ActiveRentalsReportResponse | null>(null);
  availabilityReport = signal<VehicleAvailabilityReportResponse | null>(null);

  ngOnInit(): void {
    this.selectTab('rentals');
  }

  selectTab(tab: ReportTab): void {
    this.activeTab.set(tab);
    this.errorMessage.set('');

    if (tab === 'rentals') {
      this.loadRentalsReport();
    } else if (tab === 'active') {
      this.loadActiveRentalsReport();
    } else {
      this.loadAvailabilityReport();
    }
  }

  loadRentalsReport(): void {
    this.loading.set(true);
    this.reportService.getRentalsReport(this.fromDate, this.toDate).subscribe({
      next: (data) => {
        this.rentalsReport.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(extractErrorMessage(err));
        this.loading.set(false);
      },
    });
  }

  loadActiveRentalsReport(): void {
    this.loading.set(true);
    this.reportService.getActiveRentalsReport().subscribe({
      next: (data) => {
        this.activeRentalsReport.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(extractErrorMessage(err));
        this.loading.set(false);
      },
    });
  }

  loadAvailabilityReport(): void {
    this.loading.set(true);
    this.reportService.getVehicleAvailabilityReport().subscribe({
      next: (data) => {
        this.availabilityReport.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(extractErrorMessage(err));
        this.loading.set(false);
      },
    });
  }

  statusLabel(status: VehicleStatus): string {
    switch (status) {
      case 'AVAILABLE': return 'Disponible';
      case 'RENTED': return 'Rentado';
      case 'UNAVAILABLE': return 'No disponible';
    }
  }

  conditionLabel(condition: ConditionStatus): string {
    switch (condition) {
      case 'OPTIMAL': return 'Óptimo';
      case 'MINOR_DETAILS': return 'Detalles menores';
      case 'MECHANICAL_FAILURE': return 'Falla mecánica';
    }
  }
}