package com.example.demo.domain;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
// Borramos el import de Relationship

@Node("Intersection")
public class IntersectionEntity {

    @Id
    private String id;

    private Double lat;
    private Double lon;

    // --- ELIMINAMOS EL SET DE NEIGHBORS ---
    // Ya no necesitamos esto porque cargamos las conexiones
    // aparte con 'findConnectionsInBoundingBox'

    public IntersectionEntity() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public Double getLon() {
        return lon;
    }

    public void setLon(Double lon) {
        this.lon = lon;
    }
}
