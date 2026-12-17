import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ConditionStatus, RentalStatus } from '../../core/enums/model.enum';
import { ClientResponse } from '../../core/models/client.model';
import { extractErrorMessage } from '../../core/models/error.model';
import { CreateRentalRequest, RentalResponse, ReturnRentalRequest } from '../../core/models/rental.model';
import { VehicleResponse } from '../../core/models/vehicle.model';
import { ClientService } from '../../core/services/client.service';
import { RentalService } from '../../core/services/rental.service';
import { VehicleService } from '../../core/services/vehicle.service';

@Component({
  selector: 'app-rentals',
  imports: [FormsModule, DecimalPipe],
  templateUrl: './rentals.component.html',
})
export class RentalsComponent implements OnInit {
  private rentalService = inject(RentalService);
  private clientService = inject(ClientService);
  private vehicleService = inject(VehicleService);

  rentals = signal<RentalResponse[]>([]);
  clients = signal<ClientResponse[]>([]);
  availableVehicles = signal<VehicleResponse[]>([]);

  loading = signal(false);
  saving = signal(false);
  showCreateForm = signal(false);
  returningRental = signal<RentalResponse | null>(null);
  errorMessage = signal('');
  successMessage = signal('');

  filterStatus: RentalStatus | '' = 'ACTIVE';

  createForm: CreateRentalRequest = this.emptyCreateForm();
  returnForm: ReturnRentalRequest = {
    returnDate: this.todayIso(),
    returnCondition: 'OPTIMAL',
  };

  ngOnInit(): void {
    this.loadRentals();
  }

  loadRentals(): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.rentalService.findAll(this.filterStatus).subscribe({
      next: (data) => {
        this.rentals.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(extractErrorMessage(err));
        this.loading.set(false);
      },
    });
  }

  openCreateForm(): void {
    this.returningRental.set(null);
    this.errorMessage.set('');
    this.successMessage.set('');
    this.createForm = this.emptyCreateForm();
    this.showCreateForm.set(true);

    this.clientService.findAll().subscribe({
      next: (data) => {
        this.clients.set(data);
        if (data.length > 0 && !this.createForm.clientId) {
          this.createForm.clientId = data[0].id;
        }
      },
      error: (err) => this.errorMessage.set(extractErrorMessage(err)),
    });

    this.vehicleService.findAvailable().subscribe({
      next: (data) => {
        this.availableVehicles.set(data);
        if (data.length > 0 && !this.createForm.vehicleId) {
          this.createForm.vehicleId = data[0].id;
        }
      },
      error: (err) => this.errorMessage.set(extractErrorMessage(err)),
    });
  }

  selectedVehicle(): VehicleResponse | undefined {
    return this.availableVehicles().find((v) => v.id === this.createForm.vehicleId);
  }

  estimatedDays(): number {
    if (!this.createForm.startDate || !this.createForm.endDate) return 0;
    const start = new Date(this.createForm.startDate + 'T00:00:00');
    const end = new Date(this.createForm.endDate + 'T00:00:00');
    const diff = Math.round((end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24));
    if (diff < 0) return 0;
    return Math.max(1, diff);
  }

  estimatedTotal(): number {
    const vehicle = this.selectedVehicle();
    if (!vehicle) return 0;
    return vehicle.dailyRate * this.estimatedDays();
  }

  submitCreate(): void {
    if (!this.createForm.clientId || !this.createForm.vehicleId) {
      this.errorMessage.set('Selecciona un cliente y un vehículo disponible.');
      return;
    }

    this.saving.set(true);
    this.errorMessage.set('');
    this.successMessage.set('');

    this.rentalService.create(this.createForm).subscribe({
      next: () => {
        this.saving.set(false);
        this.showCreateForm.set(false);
        this.successMessage.set('Renta registrada correctamente. El vehículo quedó bloqueado.');
        this.loadRentals();
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMessage.set(extractErrorMessage(err));
      },
    });
  }

  openReturnForm(rental: RentalResponse): void {
    this.showCreateForm.set(false);
    this.errorMessage.set('');
    this.successMessage.set('');
    this.returningRental.set(rental);
    this.returnForm = {
      returnDate: this.todayIso(),
      returnCondition: rental.initialCondition,
    };
  }

  submitReturn(): void {
    const rental = this.returningRental();
    if (!rental) return;

    this.saving.set(true);
    this.errorMessage.set('');
    this.successMessage.set('');

    this.rentalService.registerReturn(rental.id, this.returnForm).subscribe({
      next: () => {
        this.saving.set(false);
        this.returningRental.set(null);
        const msg =
          this.returnForm.returnCondition === 'MECHANICAL_FAILURE'
            ? 'Devolución registrada. El vehículo quedó NO DISPONIBLE por falla mecánica.'
            : 'Devolución registrada. El vehículo volvió a estar disponible.';
        this.successMessage.set(msg);
        this.loadRentals();
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMessage.set(extractErrorMessage(err));
      },
    });
  }

  conditionLabel(condition: ConditionStatus | null): string {
    if (!condition) return '—';
    switch (condition) {
      case 'OPTIMAL': return 'Óptimo';
      case 'MINOR_DETAILS': return 'Detalles menores';
      case 'MECHANICAL_FAILURE': return 'Falla mecánica';
    }
  }

  private emptyCreateForm(): CreateRentalRequest {
    const today = this.todayIso();
    return {
      clientId: 0,
      vehicleId: 0,
      startDate: today,
      endDate: this.addDaysIso(1),
    };
  }

  private todayIso(): string {
    return new Date().toLocaleDateString('en-CA');
  }

  private addDaysIso(days: number): string {
    const d = new Date();
    d.setDate(d.getDate() + days);
    return d.toLocaleDateString('en-CA');
  }
}