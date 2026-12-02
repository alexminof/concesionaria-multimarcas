# Concesionaria Multimarcas

Aplicación de consola en Java para gestionar el catálogo y las ventas de una concesionaria que comercializa **automóviles, camionetas y motocicletas**, nuevas (0 km) y usadas (con kilometraje).

Trabajo Final Integrador de **Programación II** — Tecnicatura Universitaria en Programación, 2026.

```
================================================================
  CONCESIONARIA MULTIMARCAS DEL SUR
  Sistema de catálogo y ventas · v1.0.0
================================================================
  Unidades: 12   Ventas: 2    Disponibles: 9

  1) Registrar vehículo            6) Registrar venta
  2) Listar catálogo               7) Eliminar vehículo
  3) Buscar vehículo               8) Reportes y ventas
  4) Actualizar precio             9) Cargar datos de ejemplo
  5) Reservar o liberar reserva    0) Salir

================================================================
  Escriba '*' en cualquier paso para cancelar la operación en curso.
```

---

## 1. Funcionalidades

| Opción | Qué hace |
| --- | --- |
| **1. Registrar vehículo** | Alta guiada de autos, camionetas y motos con control de cada dato, vista previa y confirmación. |
| **2. Listar catálogo** | Tabla completa o filtrada por tipo, marca, condición, estado comercial o texto libre. |
| **3. Buscar vehículo** | Búsqueda por código interno, por dominio/patente o por texto; muestra la ficha comercial. |
| **4. Actualizar precio** | Cambia el precio base de una unidad no vendida y recalcula el precio de venta. |
| **5. Reservar / liberar** | Pasa una unidad de `DISPONIBLE` a `RESERVADO` y viceversa. |
| **6. Registrar venta** | Captura comprador, forma de pago y emite el comprobante con el total calculado. |
| **7. Eliminar vehículo** | Baja lógica del catálogo; rechaza unidades con venta registrada. |
| **8. Reportes y ventas** | Conteos por tipo, marca, condición y estado; promedio, valor del stock, extremos y facturación. |
| **9. Cargar datos de ejemplo** | Reinicia el catálogo con 12 unidades, 2 ventas y 1 reserva para demostrar el sistema. |
| **0. Salir** | Cierra la aplicación mostrando un mensaje de despedida. |

Extras de interacción:

- Cancelación de cualquier formulario escribiendo `*`.
- Reintento automático ante datos inválidos, con mensaje que muestra lo tipeado.
- Acepta importes como `15000000`, `15.000.000,50` o `15000000.50`.
- Tabla con columnas alineadas y truncado controlado; menú en dos columnas con ancho calculado.
- Color automático: solo cuando la terminal interpreta ANSI (Windows Terminal, VS Code, Linux/macOS). En la consola clásica de `cmd.exe` el texto sale limpio, sin códigos visibles.
- Argumentos `--sin-demo` (catálogo vacío), `--color` y `--sin-color` (fuerzan o desactivan el color). También se puede usar `CONSOLA_COLOR=1|0`.

---

## 2. Requisitos y ejecución

- **JDK 17 o superior** (desarrollado y probado con Temurin 25).
- No requiere Maven, Gradle ni librerías externas: se compila con `javac` y se ejecuta con `java`.

### Windows (recomendado)

```powershell
.\compilar.ps1          # compila y genera dist\concesionaria.jar
.\ejecutar.ps1          # ejecuta la aplicación
.\probar.ps1            # compila y corre las 23 pruebas
.\ejecutar.ps1 --sin-demo
```

También se puede hacer doble clic en `ejecutar.bat` (configura UTF-8 y llama al script).

> Si PowerShell bloquea los scripts, ejecutar una vez:
> `Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass`

### Manual (cualquier sistema)

```bash
javac -encoding UTF-8 -d out/classes $(find src/main/java -name "*.java")
java -cp out/classes ar.edu.tecnicatura.prog2.concesionaria.Aplicacion
```

En PowerShell el classpath se separa con `;` en Windows y `:` en Linux/macOS.

---

## 3. Estructura

```
Proyecto predeterminado/
├── src/main/java/ar/edu/tecnicatura/prog2/concesionaria/
│   ├── Aplicacion.java              # main: arma las piezas y arranca el menú
│   ├── modelo/                      # DISEÑO: dominio del negocio
│   │   ├── VehiculoVendible.java    # interfaz (contrato comercial)
│   │   ├── Vehiculo.java            # clase abstracta
│   │   ├── Automovil.java
│   │   ├── Camioneta.java
│   │   ├── Motocicleta.java
│   │   ├── Marca.java               # enums
│   │   ├── Color.java
│   │   ├── TipoCarroceria.java
│   │   ├── TipoMotocicleta.java
│   │   ├── Condicion.java
│   │   ├── EstadoComercial.java
│   │   ├── FormaDePago.java
│   │   ├── Cliente.java             # JavaBean
│   │   └── Venta.java               # POJO inmutable
│   ├── negocio/                     # NEGOCIO: reglas y servicios
│   │   ├── Concesionaria.java       # catálogo, ventas, operaciones
│   │   ├── ValidadorVehiculo.java   # reglas de datos
│   │   ├── GeneradorCodigos.java    # códigos AUT-0001, CAM-0001...
│   │   ├── FiltroVehiculo.java      # criterio combinable de búsqueda
│   │   ├── GeneradorReportes.java   # indicadores con streams
│   │   ├── ReporteInventario.java   # POJO de salida
│   │   └── DatosDemo.java           # catálogo de ejemplo
│   ├── consola/                     # PRESENTACIÓN: entrada/salida
│   │   ├── EntradaConsola.java      # wrapper de Scanner + data-entry
│   │   ├── FormularioVehiculo.java  # alta guiada
│   │   ├── MenuPrincipal.java       # menú y despacho de opciones
│   │   ├── TablaVehiculos.java      # tablas y fichas
│   │   └── VistaReportes.java       # reportes en consola
│   ├── excepciones/                 # errores de negocio
│   │   ├── ConcesionariaException.java
│   │   ├── DatosInvalidosException.java
│   │   ├── VehiculoDuplicadoException.java
│   │   ├── VehiculoNoEncontradoException.java
│   │   ├── VehiculoNoDisponibleException.java
│   │   ├── OperacionNoPermitidaException.java
│   │   └── OperacionCanceladaException.java
│   └── util/Formato.java            # moneda, enteros y porcentajes es-AR
├── src/test/java/.../PruebasConcesionaria.java
├── docs/index.html                  # página interactiva (abrir en el navegador)
├── RELEASE.md                       # notas de la versión 1.0.0
├── compilar.ps1 / ejecutar.ps1 / probar.ps1 / ejecutar.bat
└── odd/tasks/concesionaria-multimarcas.md
```

---

## 4. Arquitectura: Diseño vs. Negocio

La consigna pide separar **diseño** (cómo está modelado el dominio) de **negocio** (qué reglas se aplican). La aplicación se organiza en capas con una única dirección de dependencia:

```
        +---------------------------+
        |  consola (presentación)   |  Lee teclado, imprime, no decide reglas.
        +-------------+-------------+
                      | usa
        +-------------v-------------+
        |  negocio (servicios)      |  Valida, calcula, mantiene colecciones.
        +-------------+-------------+
                      | usa
        +-------------v-------------+
        |  modelo (dominio)         |  Datos, enums, precio polimórfico, contrato.
        +-------------+-------------+
                      | usa
        +-------------v-------------+
        |  excepciones / util       |  Errores propios y formato común.
        +---------------------------+
```

| Capa | Responsabilidad | No hace |
| --- | --- | --- |
| `modelo` | Representar vehículos, clientes y ventas. Calcular el precio con polimorfismo. Definir el contrato `VehiculoVendible`. | Leer teclado, imprimir, validar rangos de negocio. |
| `negocio` | Validar datos, controlar duplicados, asignar códigos, cambiar estados, calcular reportes. | Formatear tablas ni preguntar confirmaciones. |
| `consola` | Menús, formularios, tablas, mensajes, captura de excepciones. | Decidir precios o modificar el catálogo directamente. |
| `excepciones` | Comunicar fallos de negocio esperables. | Reemplazar errores de programación (`IllegalArgumentException`). |

Beneficio concreto: se puede reemplazar la consola por una API o una interfaz web sin tocar el modelo ni las reglas; y se pueden probar las reglas sin simular teclado.

---

## 5. Modelo de dominio

```
                 +----------------------------------+
                 |    <<interface>>                 |
                 |      VehiculoVendible            |
                 |  + calcularPrecioVenta()         |
                 |  + estaDisponible()              |
                 |  + getFichaComercial()           |
                 +----------------+-----------------+
                                  | implementa
                 +----------------v-----------------+
                 |        Vehiculo (abstracta)      |
                 |  marca, modelo, año, color       |
                 |  precioBase, condición, km       |
                 |  dominio, estado comercial        |
                 |  + calcularPrecioVenta() final   |  plantilla
                 |  # calcularDepreciacion()        |  abstracto
                 +----+-------------+---------+-----+
                      |             |         |
              +-------v---+  +------v----+ +--v-----------+
              | Automovil |  | Camioneta | | Motocicleta  |
              | carrocería|  | carga kg  | | tipo, cc     |
              | puertas   |  | cabina    | |              |
              +-----------+  +-----------+ +--------------+
```

- **Herencia:** los tres subtipos comparten lo común y agregan su detalle técnico.
- **Polimorfismo:** `calcularPrecioVenta()` es `final` en la base y delega en `calcularDepreciacion()`; cada subtipo define su curva.
- **Interfaz:** `VehiculoVendible` transmite el comportamiento comercial y permite que consola/negocio trabajen contra el contrato.
- **Comparable:** el orden natural del catálogo es por precio de venta (`compareTo`).
- **`equals`/`hashCode`:** usan el código interno, porque dos unidades iguales siguen siendo inventario distinto.
- **`toString`:** resumen legible para mensajes y listados.

### Datos que pide la dirección

Marca, modelo, año, color y carrocería (o tipo de motocicleta) están presentes en todos los vehículos. Además se registran precio base, condición, kilometraje, dominio y estado comercial, y por cada venta: comprador, forma de pago, fecha y total.

---

## 6. Reglas de negocio

### Precio de venta

| Caso | Fórmula |
| --- | --- |
| 0 km | `precioBase × 1,03` (3 % de gastos de entrega y patentamiento) |
| Usado | `precioBase × (1 − depreciación)` |

Depreciación por tipo (con tope):

| Tipo | Por año de antigüedad | Por cada 10.000 km | Tope |
| --- | --- | --- | --- |
| Automóvil | 6,0 % | 0,25 % | 45 % |
| Camioneta | 4,5 % | 0,15 % | 35 % |
| Motocicleta | 9,0 % | 0,40 % | 55 % |

Antigüedad = `2026 − año`, mínimo 1. Todos los importes se redondean a dos decimales.

Ejemplo: Toyota Corolla 2022 usado, 45.000 km, base $15.000.000 →
`6 % × 4 + 0,25 % × 4,5 = 25,125 %` de depreciación → precio de venta **$11.231.250,00**.

### Forma de pago sobre el total

| Forma | Ajuste |
| --- | --- |
| Efectivo | sin ajustes |
| Transferencia | −5 % |
| Tarjeta de crédito | +10 % |
| Financiado | +15 % |

### Validaciones principales

- Modelo de 2 a 40 caracteres; año entre 1980 y 2027; precio entre $1.000 y $500.000.000.
- 0 km ⇒ kilometraje exactamente 0. Usado ⇒ kilometraje entre 1 y 1.000.000 y año no posterior a 2026.
- Usado ⇒ dominio obligatorio. Formatos aceptados: `AA123BB` (Mercosur), `AAA123` (anterior) y `A123BCD` (moto). Se normaliza a mayúsculas y sin separadores.
- Dominio único: no puede repetirse entre unidades.
- Automóvil: carrocería compatible y 2 a 5 puertas. Camioneta: pick-up/furgón/SUV, carga 500 a 20.000 kg e indicación de cabina. Moto: tipo y cilindrada 50 a 2.000 cc.
- Comprador: nombre de 3 a 80 caracteres y documento de 7 a 11 dígitos.
- No se vende, modifica el precio ni elimina una unidad vendida.

---

## 7. Excepciones propias

| Excepción | Cuándo se lanza | Quién la usa |
| --- | --- | --- |
| `ConcesionariaException` | Base de todas las anteriores (checked). | — |
| `DatosInvalidosException` | Un dato no cumple una regla; informa el campo. | Alta, precio, venta |
| `VehiculoDuplicadoException` | El dominio ya existe; informa la unidad existente. | Alta |
| `VehiculoNoEncontradoException` | No hay unidad para el código/dominio buscado. | Búsquedas, operaciones |
| `VehiculoNoDisponibleException` | La unidad no está disponible para la operación. | Reserva, venta |
| `OperacionNoPermitidaException` | La política comercial prohíbe la operación (por ejemplo, eliminar una vendida). | Baja, precio |
| `OperacionCanceladaException` | El operador escribió `*` o se cerró la entrada. | Formularios |

El menú captura estas excepciones y muestra el mensaje sin cerrar la aplicación.

---

## 8. Cumplimiento de la consigna

| Requisito | Dónde |
| --- | --- |
| Dominio, abstracción, modelado y tipos de datos | `modelo/` completo; wrappers `Integer`, `Double`, `Boolean` en los campos |
| Organización "Diseño vs. Negocio" | Paquetes `modelo`, `negocio`, `consola`, `excepciones`, `util` |
| Documentación interna (Javadoc y comentarios) | Javadoc con `@param`, `@return`, `@throws`, `<p>`, `<strong>` en todas las clases públicas |
| Clases abstractas, herencia y polimorfismo | `Vehiculo` → `Automovil` / `Camioneta` / `Motocicleta` |
| Patrones JavaBean y POJO | JavaBean: `Cliente`; POJO: `Venta`, `ReporteInventario` |
| Interfaces y transmisión del comportamiento | `VehiculoVendible` (+ `Comparable`, `Serializable`) |
| Excepciones y excepciones propias | Paquete `excepciones` con jerarquía propia |
| Tipos enumerativos | `Marca`, `Color`, `TipoCarroceria`, `TipoMotocicleta`, `Condicion`, `EstadoComercial`, `FormaDePago` |
| Interacción con el usuario | `MenuPrincipal`, `FormularioVehiculo`, `EntradaConsola`, `TablaVehiculos` |
| Wrappers | Wrapper de `Scanner` (`EntradaConsola`), parseo con `Integer.valueOf` / `Double.valueOf`, campos wrapper y `Optional` en búsquedas |
| Colección y métodos esenciales | `ArrayList` en `Concesionaria`, `HashMap` en `GeneradorCodigos`, `EnumMap` lógico en reportes; `equals`, `hashCode`, `toString`, `compareTo` |

---

## 9. Pruebas

22 pruebas funcionales sin dependencias externas (`PruebasConcesionaria`):

```powershell
.\probar.ps1
```

Cubren precios, topes de depreciación, validaciones cruzadas, dominio duplicado, ventas, estados, filtros, reportes, inmutabilidad del listado, datos de ejemplo y los controles de entrada (reintento, coma decimal, cancelación).

Resultado esperado:

```
Pruebas ejecutadas: 22 · fallidas: 0
RESULTADO: TODO OK
```

---

## 10. Documentación adicional

- **`RELEASE.md`**: notas de la versión 1.0.0, alcance, evidencias y limitaciones.
- **`docs/index.html`**: página interactiva autocontenida (sin internet ni dependencias) con explicación del programa, simulador de precio, consola de demostración, arquitectura y estructura. Se abre con doble clic.

---

## 11. Decisiones de diseño y limitaciones

**Decisiones**

- Validación en `negocio` y no en los setters del modelo: los setters solo protegen nulos/negativos con `IllegalArgumentException`; el validador produce mensajes para el operador y una excepción de negocio.
- `calcularPrecioVenta()` final en la base: asegura que ningún subtipo pueda olvidar los gastos de entrega o el redondeo.
- Listas devueltas inmutables: la consola no puede alterar el inventario por accidente.
- Reportes con streams: agrupar y promediar queda expresado en pocas líneas verificables.
- Sin persistencia: la consigna pide una colección en memoria; guardar en archivo queda como mejora.

**Limitaciones conocidas**

- Los datos se pierden al cerrar el programa.
- La tabla asume una terminal de al menos 130 columnas; en consolas angostas se corta visualmente.
- La antigüedad se calcula contra el año 2026 codificado en `Vehiculo.ANIO_REFERENCIA`.
- No hay gestión de usuarios ni auditoría de cambios.

**Próximos pasos**

- Persistencia en CSV o serialización.
- Exportación de reportes.
- Búsqueda por rango de precio y por año.
- Pruebas con JUnit 5 si se incorpora Maven.

---

Cátedra: Programación II · Año 2026 · Alumno: completar en la entrega.
