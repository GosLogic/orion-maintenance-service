# Estas pruebas BDD garantizan la Idempotencia en la sincronizacion movil
# y la correcta gestion del ciclo de vida del vehiculo en el flujo de incidentes.
Característica: US19 - Reporte de Incidentes

  Escenario: Reportar con evidencia
    DADO una falla detectada en ruta
    CUANDO el conductor registra descripción y adjunta fotografía
    ENTONCES el sistema debe crear el incidente con evidencia

  Escenario: Validar campos obligatorios
    DADO un reporte incompleto
    CUANDO intenta enviarlo
    ENTONCES el sistema debe bloquear el registro y mostrar errores

  Escenario: Notificar al gestor
    DADO un incidente registrado correctamente
    CUANDO el sistema lo procesa
    ENTONCES debe notificar al gestor de flota

  Escenario: Priorizar incidencia crítica
    DADO una incidencia de severidad alta
    CUANDO se clasifica el reporte
    ENTONCES el sistema debe destacarlo con prioridad máxima
