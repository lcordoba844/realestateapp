# Reglas de negocio

## Responsable y origen de cada cargo

- **RN01.** La inmobiliaria cobra los gastos al propietario por separado del
  alquiler que le corresponde recibir. Tanto el propietario como el inquilino
  se identifican mediante `Client`. Todos los importes se expresan en ARS.
- **RN02.** Cada `Expense` genera un único `Charge` por el importe completo,
  incluso cuando proviene de una `Task`. También se permiten gastos sin tarea.
  El costo de la tarea se contabiliza una sola vez en la liquidación.
- **RN03.** Cada `Charge` identifica una propiedad, un período y un único
  responsable. Si le corresponde al inquilino, se vincula al `Rental` del
  período y se guarda su `tenant` como responsable. Si le corresponde al
  propietario, se guarda el propietario de ese período. Un cambio posterior
  de propietario o inquilino conserva la asignación original del cargo.
- **RN04.** Cada `Rental` tiene una tarifa inicial desde el mes de inicio.
  Cada aumento se registra en un nuevo `RentalRate` con vigencia desde el mes
  siguiente al acuerdo. Solo puede haber una tarifa activa por contrato y mes
  de entrada en vigencia. Para generar el `Charge` de alquiler de un período,
  se toma el `monthlyRent` de la tarifa activa del contrato con el mayor
  `effectivePeriod` menor o igual al período liquidado. Si falta una tarifa
  aplicable, se informa el error y se evita generar el cargo. El cargo se
  vincula al `Rental`, sin `Expense`, y conserva el importe aunque siga impago.

  Por ejemplo, con una tarifa de $300.000 desde enero y otra de $350.000 desde
  abril, marzo se liquida a $300.000 aunque se calcule en mayo. Abril y mayo
  se liquidan a $350.000.

## Liquidación mensual y registro de pagos

- **RN05.** La liquidación se consulta por cliente, propiedad y período.
  Detalla los cargos activos, su concepto, importe y estado de pago.
  Para el propietario se suman los gastos a su cargo. El alquiler cobrado
  al inquilino se mantiene separado de esa deuda.
- **RN06.** Se pueden seleccionar uno, varios o todos los cargos pendientes
  de la liquidación. El total a pagar es la suma de los cargos seleccionados.
  Cada cargo se cancela por completo. El sistema rechaza pagos parciales e
  importes excedentes y queda fuera de alcance el saldo a favor.
- **RN07.** Al confirmar una selección, el servidor verifica que los IDs sean
  distintos, que los cargos sigan pendientes y que pertenezcan a la misma
  liquidación. Obtiene los importes de la base y registra un `Payment` por
  cargo en una única transacción. Si falla cualquiera, se revierte toda la
  operación.
- **RN08.** Un cargo admite como máximo un `Payment` activo. Si se da de
  baja un pago por error de carga, se conserva el historial y el cargo activo
  vuelve a quedar pendiente. Por eso el diagrama admite varios registros
  históricos de `Payment` por `Charge`.
- **RN09.** La fecha de `Payment` indica cuándo se recibió el dinero.
  El período de la deuda se obtiene de `Charge.period`. Un cobro de abril
  aplicado a marzo reduce el saldo de marzo y figura en la caja de abril.

## Ejemplo de liquidación del propietario

| Cargo de marzo | Importe | Selección | Estado después de confirmar |
|---|---:|:---:|---|
| Gasto 1 | $20.000 | Sí | Pagado |
| Gasto 2 | $15.000 | Sí | Pagado |
| Gasto 3 | $5.000 | No | Pendiente |

La deuda inicial es de $40.000. Una confirmación por $35.000 genera dos
registros de `Payment` y deja $5.000 pendientes. También se puede pagar
$20.000 seleccionando el gasto 1 o los gastos 2 y 3. El importe por sí solo
no identifica qué gastos se cancelaron. Ninguna selección suma $23.000.

## Alcance posterior

Si queda tiempo, evaluar el descuento de gastos del alquiler cobrado antes
de transferirle el saldo al propietario. Esa modalidad requeriría distinguir
los descuentos de los pagos directos para evitar cancelar dos veces un cargo.
