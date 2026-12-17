import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ConditionStatus, VehicleStatus } from '../../core/enums/model.enum';
import { CategoryResponse } from '../../core/models/category.model';
import { extractErrorMessage } from '../../core/models/error.model';
import { VehicleRequest, VehicleResponse } from '../../core/models/vehicle.model';
import { VehicleService } from '../../core/services/vehicle.service';

@Component({
  selector: 'app-vehicles',
  imports: [FormsModule, DecimalPipe],
  templateUrl: './vehicles.component.html',
})
export class VehiclesComponent implements OnInit {
  private vehicleService = inject(VehicleService);

  vehicles = signal<VehicleResponse[]>([]);
  categories = signal<CategoryResponse[]>([]);
  loading = signal(false);
  saving = signal(false);
  showForm = signal(false);
  editingId = signal<number | null>(null);
  editingStatus = signal<VehicleStatus | null>(null);
  errorMessage = signal('');
  successMessage = signal('');

  filterCategoryId: number | null = null;
  filterStatus: VehicleStatus | '' = '';

  form: VehicleRequest = this.emptyForm();

  ngOnInit(): void {
    this.loadCategories();
    this.loadVehicles();
  }

  loadCategories(): void {
    this.vehicleService.getCategories().subscribe({
      next: (data) => this.categories.set(data),
      error: (err) => this.errorMessage.set(extractErrorMessage(err)),
    });
  }

  loadVehicles(): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.vehicleService.findAll(this.filterCategoryId, this.filterStatus).subscribe({
      next: (data) => {
        this.vehicles.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(extractErrorMessage(err));
        this.loading.set(false);
      },
    });
  }

  openCreate(): void {
    this.editingId.set(null);
    this.editingStatus.set(null);
    const defaultCat = this.categories()[0]?.id ?? 0;
    this.form = { ...this.emptyForm(), categoryId: defaultCat };
    this.errorMessage.set('');
    this.successMessage.set('');
    this.showForm.set(true);
  }

  openEdit(vehicle: VehicleResponse): void {
    this.editingId.set(vehicle.id);
    this.editingStatus.set(vehicle.status);
    this.form = {
      plateNumber: vehicle.plateNumber,
      brand: vehicle.brand,
      model: vehicle.model,
      modelYear: vehicle.modelYear,
      features: vehicle.features,
      categoryId: vehicle.categoryId,
      dailyRate: vehicle.dailyRate,
      status: vehicle.status,
      conditionStatus: vehicle.conditionStatus,
    };
    this.errorMessage.set('');
    this.successMessage.set('');
    this.showForm.set(true);
  }

  onConditionChange(): void {
    if (this.form.conditionStatus === 'MECHANICAL_FAILURE' && this.editingStatus() !== 'RENTED') {
      this.form.status = 'UNAVAILABLE';
    }
  }

  cancelForm(): void {
    this.showForm.set(false);
    this.editingId.set(null);
    this.editingStatus.set(null);
  }

  save(): void {
    this.saving.set(true);
    this.errorMessage.set('');
    this.successMessage.set('');

    const id = this.editingId();
    const request$ = id
      ? this.vehicleService.update(id, this.form)
      : this.vehicleService.create(this.form);

    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.showForm.set(false);
        this.successMessage.set(id ? 'Vehículo actualizado correctamente.' : 'Vehículo registrado correctamente.');
        this.loadVehicles();
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMessage.set(extractErrorMessage(err));
      },
    });
  }

  deleteVehicle(vehicle: VehicleResponse): void {
    if (!confirm(`¿Eliminar el vehículo ${vehicle.brand} ${vehicle.model} (${vehicle.plateNumber})?`)) {
      return;
    }

    this.errorMessage.set('');
    this.successMessage.set('');
    this.vehicleService.delete(vehicle.id).subscribe({
      next: () => {
        this.successMessage.set('Vehículo eliminado correctamente.');
        this.loadVehicles();
      },
      error: (err) => this.errorMessage.set(extractErrorMessage(err)),
    });
  }

  statusLabel(status: VehicleStatus): string {
    switch (status) {
      case 'AVAILABLE': return 'Disponible';
      case 'RENTED': return 'Rentado';
      case 'UNAVAILABLE': return 'No disponible';
    }
  }

  statusBadge(status: VehicleStatus): string {
    switch (status) {
      case 'AVAILABLE': return 'bg-success';
      case 'RENTED': return 'bg-warning text-dark';
      case 'UNAVAILABLE': return 'bg-danger';
    }
  }

  conditionLabel(condition: ConditionStatus): string {
    switch (condition) {
      case 'OPTIMAL': return 'Óptimo';
      case 'MINOR_DETAILS': return 'Detalles menores';
      case 'MECHANICAL_FAILURE': return 'Falla mecánica';
    }
  }

  conditionBadge(condition: ConditionStatus): string {
    switch (condition) {
      case 'OPTIMAL': return 'bg-success-subtle text-success border border-success';
      case 'MINOR_DETAILS': return 'bg-warning-subtle text-warning-emphasis border border-warning';
      case 'MECHANICAL_FAILURE': return 'bg-danger-subtle text-danger border border-danger';
    }
  }

  private emptyForm(): VehicleRequest {
    return {
      plateNumber: '',
      brand: '',
      model: '',
      modelYear: new Date().getFullYear(),
      features: '',
      categoryId: 0,
      dailyRate: 500,
      status: 'AVAILABLE',
      conditionStatus: 'OPTIMAL',
    };
  }
}