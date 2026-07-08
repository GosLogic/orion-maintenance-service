# Estas pruebas BDD garantizan la Idempotencia en la sincronizacion movil
# y la correcta gestion del ciclo de vida del vehiculo en el flujo de mantenimiento.
Característica: US12 - Alertas de Kilometraje

  Escenario: Generar alerta por umbral
    DADO un umbral configurado para mantenimiento
    CUANDO el kilometraje supera el límite
    ENTONCES el sistema debe crear una alerta automática

  Escenario: Notificar al responsable
    DADO una alerta de mantenimiento activa
    CUANDO el gestor abre notificaciones
    ENTONCES debe visualizar unidad afectada y tipo de servicio recomendado

  Escenario: Reiniciar ciclo tras mantenimiento
    DADO que se registró el servicio realizado
    CUANDO se confirma el mantenimiento
    ENTONCES el sistema debe reiniciar el ciclo de control de kilometraje

  Escenario: Visualizar próximos mantenimientos
    DADO varias unidades registradas
    CUANDO el gestor consulta el panel
    ENTONCES debe ver el orden de prioridad por proximidad al umbral
