-- El evento reserva.creada lleva el token del medio de pago hasta pago-ms
ALTER TABLE eventos_pendientes ADD COLUMN token_pago VARCHAR(40);
