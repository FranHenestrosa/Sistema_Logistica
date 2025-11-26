package com.example.demo.repository;

import com.example.demo.domain.ConnectionProjection;
import com.example.demo.domain.IntersectionEntity;
import org.springframework.data.neo4j.repository.ReactiveNeo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface MapRepository extends ReactiveNeo4jRepository<IntersectionEntity, String> {

  Mono<IntersectionEntity> findById(String id);

  // --- QUERY SIMPLIFICADA ---
  // Solo devolvemos 'n' (el nodo). Quitamos los 'collect(r)' y 'collect(m)'
  // porque ya no tenemos dónde guardarlos en la entidad.
  @Query("""
          MATCH (n:Intersection)
          WHERE n.lat >= $minLat AND n.lat <= $maxLat
            AND n.lon >= $minLon AND n.lon <= $maxLon
          RETURN n
      """)
  Flux<IntersectionEntity> findNodesInBoundingBox(double minLat, double maxLat, double minLon, double maxLon);

  // Esta query se queda IGUAL, porque devuelve un DTO (ConnectionProjection), no
  // la Entidad.
  @Query("""
          MATCH (n:Intersection)-[r:STREET]->(m:Intersection)
          WHERE n.lat >= $minLat AND n.lat <= $maxLat
            AND n.lon >= $minLon AND n.lon <= $maxLon
            AND m.lat >= $minLat AND m.lat <= $maxLat
            AND m.lon >= $minLon AND m.lon <= $maxLon
          RETURN n.id AS from, m.id AS to, r.distance AS weight
      """)
  Flux<ConnectionProjection> findConnectionsInBoundingBox(double minLat, double maxLat, double minLon, double maxLon);

  // Buscar la intersección más cercana a un punto (Lat/Lon)
  // Usamos un Bounding Box pequeño (+/- 0.005 grados) para que sea rápido usando
  // índices.
  @Query("""
          MATCH (n:Intersection)
          WHERE n.lat >= $lat - 0.005 AND n.lat <= $lat + 0.005
            AND n.lon >= $lon - 0.005 AND n.lon <= $lon + 0.005
          WITH n, (n.lat - $lat)^2 + (n.lon - $lon)^2 AS distanceSq
          ORDER BY distanceSq ASC
          LIMIT 1
          RETURN n
      """)
  Mono<IntersectionEntity> findNearestNode(double lat, double lon);
}