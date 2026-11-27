-- Token de pago: lo genera pago-ms al validar la tarjeta o el Yape del cliente (como Culqi o Mercado Pago).
-- Nunca se guarda el número completo de la tarjeta ni el CVV: solo el medio enmascarado y el resultado.
CREATE TABLE tokens_pago (
    token          VARCHAR(40)  PRIMARY KEY,
    id_cliente     VARCHAR(36)  NOT NULL,
    metodo         VARCHAR(20)  NOT NULL,
    medio          VARCHAR(40)  NOT NULL,
    aprobado       BOOLEAN      NOT NULL,
    motivo_rechazo VARCHAR(120),
    usado          BOOLEAN      NOT NULL DEFAULT FALSE,
    creado_en      TIMESTAMP    NOT NULL DEFAULT now()
);

-- El pago guarda con qué medio se pagó (ej. "Visa •••• 1111") y, si falló, por qué
ALTER TABLE pagos ADD COLUMN medio VARCHAR(40);
ALTER TABLE pagos ADD COLUMN motivo_rechazo VARCHAR(120);
