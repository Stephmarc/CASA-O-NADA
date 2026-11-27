import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ClienteService } from './cliente-service';
import { Cliente } from './cliente.model';

// Perfil del cliente: datos de contacto y consulta opcional de DNI/RUC
@Component({
  selector: 'app-perfil',
  imports: [FormsModule],
  templateUrl: './perfil.html',
})
export class Perfil implements OnInit {
  private readonly clienteService = inject(ClienteService);

  protected readonly mensaje = signal('');
  protected form: Cliente = {
    tipoDocumento: 'DNI',
    documento: '',
    nombre: '',
    correo: '',
    telefono: '',
    direccion: '',
  };

  ngOnInit(): void {
    this.clienteService.obtenerMiPerfil().subscribe({
      next: (cliente) => (this.form = cliente),
      error: () => this.mensaje.set('Completa tu perfil para poder coordinar tus reservas.'),
    });
  }

  guardar(): void {
    this.clienteService.guardarMiPerfil(this.form).subscribe({
      next: () => this.mensaje.set('Perfil guardado.'),
      error: () => this.mensaje.set('Revisa los datos: el documento debe ser único y tener 8 (DNI) u 11 (RUC) dígitos.'),
    });
  }

  consultar(): void {
    this.clienteService.consultarDocumento(this.form.tipoDocumento, this.form.documento).subscribe({
      next: (datos) => {
        this.form.nombre =
          datos.razonSocial || [datos.nombres, datos.apellidoPaterno, datos.apellidoMaterno].filter(Boolean).join(' ');
        this.mensaje.set('Datos encontrados. Verifícalos antes de guardar.');
      },
      error: () => this.mensaje.set('La consulta no está disponible. Puedes escribir tus datos.'),
    });
  }
}
