import osmnx as ox
import pandas as pd

# 1. CONFIGURACIÓN: Elige tu barrio y ciudad
LUGAR = "Palermo, Buenos Aires, Argentina" 
# O prueba: "Microcentro, Buenos Aires, Argentina"

print(f"Descargando mapa de {LUGAR}...")

# 2. DESCARGA: Obtiene el grafo de calles (network_type='drive' para autos)
G = ox.graph_from_place(LUGAR, network_type='drive')

# 3. CONVERSIÓN: Pasa el grafo a GeoDataFrames
nodes, edges = ox.graph_to_gdfs(G)

# 4. LIMPIEZA DE NODOS (Intersecciones)
# Solo queremos ID, Latitud y Longitud
nodes_csv = nodes[['y', 'x']].reset_index()
nodes_csv.columns = ['id', 'lat', 'lon']

# 5. LIMPIEZA DE ARISTAS (Calles)
# Solo queremos Origen, Destino, Distancia, Nombre y Sentido
edges_csv = edges.reset_index()[['u', 'v', 'length', 'name', 'oneway', 'maxspeed']]
edges_csv.columns = ['source', 'target', 'distance', 'name', 'oneway', 'maxspeed']

# Limpieza de datos sucios en maxspeed (a veces viene como lista)
def clean_speed(val):
    if isinstance(val, list):
        val = val[0] # Si hay dos velocidades, tomar la primera
    try:
        return float(val.replace(' km/h', '')) if isinstance(val, str) else float(val)
    except:
        return 40.0 # Velocidad por defecto urbana

edges_csv['maxspeed'] = edges_csv['maxspeed'].apply(clean_speed)
edges_csv['maxspeed'] = edges_csv['maxspeed'].fillna(40.0)

# 6. GUARDAR
print("Guardando archivos CSV...")
nodes_csv.to_csv('intersections.csv', index=False)
edges_csv.to_csv('streets.csv', index=False)

print(f"¡Listo! Se generaron 'intersections.csv' ({len(nodes_csv)} nodos) y 'streets.csv' ({len(edges_csv)} calles).")