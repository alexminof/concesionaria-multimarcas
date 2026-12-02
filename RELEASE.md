# Release notes — Concesionaria Multimarcas v1.0.0

**Fecha:** 17 de noviembre de 2026
**Tipo:** primera versión funcional (entrega del Trabajo Final Integrador)
**Plataforma:** Java 17+ (probado con Temurin 25 en Windows 11)
**Artefacto:** `dist/concesionaria.jar` (generado con `.\compilar.ps1`)

---

## Resumen

La versión 1.0.0 entrega una aplicación de consola completa para una concesionaria multimarcas: alta, consulta, modificación, reserva, venta y baja de automóviles, camionetas y motocicletas, tanto 0 km como usadas. Incluye un modelo de dominio documentado, reglas de precio explícitas, validación centralizada, reportes de inventario y una página HTML interactiva que explica el sistema a cualquier persona.

No requiere dependencias externas ni base de datos. El catálogo vive en memoria y se inicializa con datos de ejemplo para poder demostrar el sistema en segundos.

---

## Novedades funcionales

### Catálogo

- Alta guiada por tipo de vehículo con validación campo por campo y confirmación final.
- Códigos internos correlativos por tipo: `AUT-0001`, `CAM-0001`, `MOT-0001`.
- Listado en tabla con filtros por tipo, marca, condición, estado comercial y texto libre.
- Búsqueda por código, por dominio/patente o por texto, con ficha comercial completa.
- Actualización de precio base con recálculo automático del precio de venta.
- Reserva y liberación de reserva con control de estados.
- Baja del catálogo; se rechaza si la unidad ya fue vendida.

### Ventas

- Registro con datos del comprador, documento validado, contacto opcional y forma de pago.
- Comprobante con número correlativo, fecha, vehículo, comprador, precio de lista y total.
- Ajustes por forma de pago: efectivo sin ajuste, transferencia −5 %, tarjeta +10 %, financiado +15 %.
- La unidad pasa a `VENDIDO` y no puede volver a venderse, modificarse ni eliminarse.

### Reportes

- Totales por tipo, marca (ordenado de mayor a menor), condición y estado comercial.
- Precio promedio y valor total del stock disponible.
- Unidad más cara y más barata del stock disponible.
- Historial de ventas y facturación acumulada.

### Experiencia de consola

- Menú numerado con estado resumido del negocio en cada vuelta.
- Cancelación de formularios con `*` en cualquier paso.
- Reintento automático de datos inválidos, mostrando el valor tipeado.
- Importes aceptados como `15000000`, `15.000.000,50` o `15000000.50`.
- Color solo cuando la terminal interpreta ANSI: Windows Terminal, VS Code, Linux o macOS. En la consola clásica de `cmd.exe` el texto sale limpio, sin códigos `←[36m` a la vista.
- `--sin-demo` para arrancar sin datos de ejemplo; `--color` y `--sin-color` para forzar el color (también con `CONSOLA_COLOR=1|0`).
- Menú principal en dos columnas con ancho calculado y submenús con una opción por línea, para que ninguna etiqueta se monte sobre la siguiente.

---

## Novedades técnicas

| Área | Implementación |
| --- | --- |
| Arquitectura | Capas `modelo` (diseño), `negocio`, `consola`, `excepciones`, `util` |
| Herencia y polimorfismo | `Vehiculo` abstracta → `Automovil`, `Camioneta`, `Motocicleta` |
| Contrato | Interfaz `VehiculoVendible` implementada por la jerarquía |
| Patrones | JavaBean (`Cliente`) y POJO (`Venta`, `ReporteInventario`) |
| Enumerativos | 7 enums de dominio, con etiquetas y reglas propias |
| Excepciones | Jerarquía `ConcesionariaException` + 6 subclases con contexto |
| Colecciones | `ArrayList` para catálogo y ventas, `HashMap` para contadores, agrupaciones con streams |
| Métodos esenciales | `equals`/`hashCode` por código, `toString` legible, `compareTo` por precio |
| Wrappers | `Integer`/`Double`/`Boolean` en el modelo, `Integer.valueOf`/`Double.valueOf` en el parseo, `Optional` en búsquedas, `EntradaConsola` como wrapper de `Scanner` |
| Documentación | Javadoc completo con `@param`, `@return`, `@throws`, `<p>`, `<strong>` |
| Formato | Locale `es-AR` centralizado en `util/Formato` |
| Pruebas | 22 casos funcionales sin dependencias, con código de salida para CI |

### Reglas de precio incorporadas

- 0 km: `precioBase × 1,03`.
- Usados: depreciación = años × tasa anual + (km / 10.000) × tasa por km, con tope por tipo (auto 45 %, camioneta 35 %, moto 55 %).
- Redondeo comercial a dos decimales.

---

## Correcciones incluidas durante el desarrollo

- Se agregó el formato de dominio de motocicleta `A123BCD`, además de `AA123BB` y `AAA123`, porque las motos no usan el formato Mercosur de autos.
- Se corrigió la interpretación de importes para distinguir separador de miles (`15.000.000,50`) de punto decimal (`15000000.50`).
- Se eliminó el doble salto de línea en las tablas de consola.

---

## Evidencia de verificación

Compilación limpia y suite completa:

```
Pruebas ejecutadas: 22 · fallidas: 0
RESULTADO: TODO OK
```

Se verificó además una corrida real de consola con entrada redirigida: reportes, listado completo, ficha por código, actualización de precio, venta de una moto y cierre de la aplicación, comprobando los totales y los cambios de estado en cada paso.

Casos cubiertos por la suite:

1. Precio de un 0 km con gastos de entrega.
2. Depreciación de un usado por años y kilómetros.
3. Tope de depreciación por tipo.
4. Rechazo de 0 km con kilometraje.
5. Rechazo de usado sin kilometraje.
6. Rechazo de año fuera de rango.
7. Dominio obligatorio, formato válido y normalización.
8. Dominio duplicado.
9. Código inexistente con excepción propia.
10. Venta exitosa, estado e historial.
11. Venta duplicada rechazada.
12. Ajuste por forma de pago.
13. Baja de unidad vendida rechazada.
14. `equals`/`hashCode` por código.
15. Orden natural por precio.
16. Filtros combinados.
17. Reporte de inventario (conteos, valor de stock, extremos).
18. Listado inmutable.
19. Datos de ejemplo (12 unidades, 2 ventas, 1 reserva).
20. Reintento de entrada inválida.
21. Importes con coma decimal y separador de miles.
22. Cancelación con `*`.

---

## Compatibilidad

| Entorno | Estado |
| --- | --- |
| Windows 11 + PowerShell 5.1/7 + Temurin 25 | Verificado |
| Windows + `ejecutar.bat` | Verificado (configura UTF-8) |
| Linux/macOS con JDK 17+ | Compatible (compilación manual documentada) |
| Consola de 80 columnas | Limitado: la tabla necesita ~130 columnas |

---

## Instalación y ejecución

```powershell
# 1. Compilar (genera out\classes y dist\concesionaria.jar)
.\compilar.ps1

# 2. Ejecutar
.\ejecutar.ps1

# 3. Verificar
.\probar.ps1
```

Si PowerShell bloquea la ejecución de scripts:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
```

---

## Limitaciones conocidas

- Sin persistencia: los datos se pierden al cerrar.
- Sin autenticación ni roles.
- Año de referencia fijo en 2026.
- Sin exportación de reportes a archivo.
- La tabla de listado requiere terminal ancha.

---

## Próximos pasos (roadmap)

- **1.1.0** — Persistencia en CSV y carga al iniciar.
- **1.2.0** — Exportación de reportes y comprobantes a texto/CSV.
- **1.3.0** — Búsquedas por rango de precio y año, y ordenamientos configurables.
- **2.0.0** — Separación de la vista para permitir una interfaz web sobre la misma capa de negocio.

---

## Archivos principales de la entrega

| Archivo | Contenido |
| --- | --- |
| `README.md` | Guía de uso, arquitectura, reglas y cumplimiento de la consigna |
| `RELEASE.md` | Estas notas de versión |
| `docs/index.html` | Explicación interactiva del programa |
| `src/main/java/**` | Código fuente (35 archivos) |
| `src/test/java/**` | Suite de pruebas |
| `compilar.ps1`, `ejecutar.ps1`, `probar.ps1`, `ejecutar.bat` | Automatización de compilación, ejecución y pruebas |

---

**Cátedra Programación II · 2026**
