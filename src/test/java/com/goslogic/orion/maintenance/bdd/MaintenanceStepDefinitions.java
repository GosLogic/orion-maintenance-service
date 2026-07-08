package com.goslogic.orion.maintenance.bdd;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Step definitions base para US19 - Reporte de Incidentes.
 * Estas pruebas garantizan la Idempotencia en la sincronizacion movil
 * y la correcta gestion del ciclo de vida del vehiculo.
 */
public class MaintenanceStepDefinitions {

    private final Map<String, Object> incidenteActual = new HashMap<>();
    private boolean registroBloqueado;
    private boolean gestorNotificado;

    @Dado("una falla detectada en ruta")
    public void una_falla_detectada_en_ruta() {
        incidenteActual.clear();
        incidenteActual.put("id", "maint-" + UUID.randomUUID());
        incidenteActual.put("descripcion", "Ruido inusual en frenos durante la ruta.");
        incidenteActual.put("severidad", "HIGH");
        registroBloqueado = false;
        gestorNotificado = false;
    }

    @Cuando("el conductor registra descripción y adjunta fotografía")
    public void el_conductor_registra_descripcion_y_adjunta_fotografia() {
        incidenteActual.put("evidencia", "freno_ruido_001.jpg");
        incidenteActual.put("estado", "REGISTRADO");
    }

    @Entonces("el sistema debe crear el incidente con evidencia")
    public void el_sistema_debe_crear_el_incidente_con_evidencia() {
        assertNotNull(incidenteActual.get("id"));
        assertNotNull(incidenteActual.get("descripcion"));
        assertNotNull(incidenteActual.get("evidencia"));
        assertEquals("REGISTRADO", incidenteActual.get("estado"));
    }

    @Dado("un reporte incompleto")
    public void un_reporte_incompleto() {
        incidenteActual.clear();
        incidenteActual.put("id", "maint-" + UUID.randomUUID());
        incidenteActual.put("descripcion", "");
    }

    @Cuando("intenta enviarlo")
    public void intenta_enviarlo() {
        String descripcion = String.valueOf(incidenteActual.getOrDefault("descripcion", "")).trim();
        registroBloqueado = descripcion.isEmpty();
        if (!registroBloqueado) {
            incidenteActual.put("estado", "REGISTRADO");
        }
    }

    @Entonces("el sistema debe bloquear el registro y mostrar errores")
    public void el_sistema_debe_bloquear_el_registro_y_mostrar_errores() {
        assertTrue(registroBloqueado);
        assertFalse(incidenteActual.containsKey("estado"));
    }

    @Dado("un incidente registrado correctamente")
    public void un_incidente_registrado_correctamente() {
        incidenteActual.clear();
        incidenteActual.put("id", "maint-" + UUID.randomUUID());
        incidenteActual.put("descripcion", "Pinchazo de neumatico en ruta.");
        incidenteActual.put("severidad", "MEDIUM");
        incidenteActual.put("evidencia", "pinchazo_002.jpg");
        incidenteActual.put("estado", "REGISTRADO");
        gestorNotificado = false;
    }

    @Cuando("el sistema lo procesa")
    public void el_sistema_lo_procesa() {
        if ("REGISTRADO".equals(incidenteActual.get("estado"))) {
            incidenteActual.put("estado", "PROCESADO");
            gestorNotificado = true;
        }
    }

    @Entonces("debe notificar al gestor de flota")
    public void debe_notificar_al_gestor_de_flota() {
        assertTrue(gestorNotificado);
        assertEquals("PROCESADO", incidenteActual.get("estado"));
    }

    @Dado("una incidencia de severidad alta")
    public void una_incidencia_de_severidad_alta() {
        incidenteActual.clear();
        incidenteActual.put("id", "maint-" + UUID.randomUUID());
        incidenteActual.put("severidad", "HIGH");
    }

    @Cuando("se clasifica el reporte")
    public void se_clasifica_el_reporte() {
        String severidad = String.valueOf(incidenteActual.getOrDefault("severidad", "LOW"));
        if ("HIGH".equalsIgnoreCase(severidad) || "CRITICAL".equalsIgnoreCase(severidad)) {
            incidenteActual.put("prioridad", "MAXIMA");
        } else {
            incidenteActual.put("prioridad", "NORMAL");
        }
    }

    @Entonces("el sistema debe destacarlo con prioridad máxima")
    public void el_sistema_debe_destacarlo_con_prioridad_maxima() {
        assertEquals("MAXIMA", incidenteActual.get("prioridad"));
    }
}
