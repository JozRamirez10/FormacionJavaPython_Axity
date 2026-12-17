import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ClientRequest, ClientResponse } from '../../core/models/client.model';
import { extractErrorMessage } from '../../core/models/error.model';
import { ClientService } from '../../core/services/client.service';

@Component({
  selector: 'app-clients',
  imports: [FormsModule],
  templateUrl: './clients.component.html',
})
export class ClientsComponent implements OnInit {
  private clientService = inject(ClientService);

  clients = signal<ClientResponse[]>([]);
  loading = signal(false);
  saving = signal(false);
  showForm = signal(false);
  editingId = signal<number | null>(null);
  errorMessage = signal('');
  successMessage = signal('');

  searchText = '';
  form: ClientRequest = this.emptyForm();

  ngOnInit(): void {
    this.loadClients();
  }

  loadClients(): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.clientService.findAll(this.searchText).subscribe({
      next: (data) => {
        this.clients.set(data);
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
    this.form = this.emptyForm();
    this.errorMessage.set('');
    this.successMessage.set('');
    this.showForm.set(true);
  }

  openEdit(client: ClientResponse): void {
    this.editingId.set(client.id);
    this.form = {
      fullName: client.fullName,
      address: client.address,
      birthDate: client.birthDate,
      phoneNumber: client.phoneNumber,
    };
    this.errorMessage.set('');
    this.successMessage.set('');
    this.showForm.set(true);
  }

  cancelForm(): void {
    this.showForm.set(false);
    this.editingId.set(null);
    this.form = this.emptyForm();
  }

  save(): void {
    this.saving.set(true);
    this.errorMessage.set('');
    this.successMessage.set('');

    const id = this.editingId();
    const request$ = id
      ? this.clientService.update(id, this.form)
      : this.clientService.create(this.form);

    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.showForm.set(false);
        this.successMessage.set(id ? 'Cliente actualizado correctamente.' : 'Cliente registrado correctamente.');
        this.loadClients();
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMessage.set(extractErrorMessage(err));
      },
    });
  }

  deleteClient(client: ClientResponse): void {
    if (!confirm(`¿Seguro que deseas eliminar al cliente "${client.fullName}"?`)) {
      return;
    }

    this.errorMessage.set('');
    this.successMessage.set('');
    this.clientService.delete(client.id).subscribe({
      next: () => {
        this.successMessage.set('Cliente eliminado correctamente.');
        this.loadClients();
      },
      error: (err) => this.errorMessage.set(extractErrorMessage(err)),
    });
  }

  private emptyForm(): ClientRequest {
    return { fullName: '', address: '', birthDate: '', phoneNumber: '' };
  }
}