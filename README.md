# Validador de registros de calidad de la energía (Código de Red)

Tarea – Estructura de datos: tipos de datos y estructuras (primitivos vs objetos y arreglos),
orientada a la **gestión de cumplimiento regulatorio**.

## 1. Descripción de la tarea

Sistema en Java que **valida registros de calidad de la energía** (frecuencia, factor de potencia y
armónicos) **antes de enviar los reportes periódicos a las autoridades**, conforme al **Código de Red**
(*Criterios de eficiencia, calidad, confiabilidad, continuidad, seguridad y sustentabilidad del Sistema
Eléctrico Nacional*, versión 2.0, DOF 31-12-2021) para Centros de Carga.

El programa separa dos preguntas distintas:

| Pregunta | Clase | Qué decide |
|----------|-------|------------|
| ¿El **dato** es confiable y está completo? | `LectorRegistros` + `ValidadorRegistro` | Si el registro puede entrar al reporte |
| ¿El **valor** cumple el Código de Red? | `EvaluadorCumplimiento` | Si hay que reportar un incumplimiento |

Un registro con factor de potencia 0.92 es un dato **válido** que **no cumple**: se reporta, no se descarta.
Un registro con factor de potencia 1.25 es un dato **inválido** (físicamente imposible): se corrige antes de enviar.

El proyecto contrasta **tipos primitivos** (`int`, `double`, `char`, `boolean`), **objetos compuestos**
(`RegistroCalidad`, `PuntoConexion`, `LocalDateTime`) y **arreglos** (`ColeccionRegistros`).

## 2. Estructura del proyecto

| Archivo | Responsabilidad |
|---------|-----------------|
| `src/PuntoConexion.java` | Objeto compuesto: nombre, tensión (kV) y razón de corto circuito Icc/IL |
| `src/RegistroCalidad.java` | Entidad: mezcla primitivos y objetos |
| `src/LectorRegistros.java` | Convierte una línea de texto en objeto; valida el **formato** |
| `src/ValidadorRegistro.java` | Valida los **datos**: faltantes, rangos físicos, medición válida |
| `src/EvaluadorCumplimiento.java` | Compara contra los límites del Código de Red |
| `src/ColeccionRegistros.java` | Contenedor con arreglo de tamaño fijo |
| `src/TiposDatos.java` | Tabla de tipos, justificación por atributo y contraste de memoria |
| `src/Main.java` | Programa principal (flujo completo y dictamen) |
| `src/PruebasCodigoRed.java` | 45 casos de prueba |
| `docs/salida_main.txt` | Salida real de `Main` |
| `docs/salida_pruebas.txt` | Salida real de `PruebasCodigoRed` |

## 3. Flujo del programa

```
Líneas de texto ─► LectorRegistros ─► ¿formato correcto? ─ no ─► FORMATO INVALIDO (se rechaza)
(id;fecha;punto;…)                            │ sí
                                              ▼
                                  ColeccionRegistros (arreglo)
                                              │
                                              ▼
                                   ValidadorRegistro ─ ¿datos válidos? ─ no ─► DATO INVALIDO (no entra al reporte)
                                              │ sí
                                              ▼
                                EvaluadorCumplimiento ─► CUMPLE / NO CUMPLE (+ motivos)
                                              │
                                              ▼
                       Resumen del periodo ─► Dictamen (¿enviar? ¿Plan de Trabajo?)
```

## 4. Pasos que sigue el programa

1. **Paso 0 – Tipos de datos:** imprime la tabla de tipos primitivos (bytes y rango reales), el tipo elegido para cada atributo, una demostración de por qué se usa `double` y no `float`, y el contraste de memoria.
2. **Paso 1 – Formato:** recorre las 22 líneas de ejemplo y convierte cada campo a su tipo. Se rechaza la línea si hay texto donde va un número, una fecha imposible (mes 13, 30 de febrero), un booleano distinto de `true`/`false`, faltan campos o la línea está vacía.
3. **Paso 2 – Datos y cumplimiento:** para cada registro leído:
   - **Validación de datos** (si falla, el registro no es apto para el reporte).
   - **Evaluación del Código de Red** (solo para los registros aptos).
4. **Paso 3 – Resumen y dictamen:** cuenta registros, calcula el porcentaje de cumplimiento de factor de potencia, DATD y frecuencia, estadísticas (promedio, máximo y mínimos) y emite el dictamen.

## 5. Reglas aplicadas

### 5.1 Validación de datos (`ValidadorRegistro`)

| Regla | Condición válida |
|-------|------------------|
| Id de medidor | > 0 |
| Marca de tiempo | presente |
| Punto de conexión | presente y con nombre |
| Tensión | 0 < kV ≤ 161 (alcance del programa) |
| Icc/IL | > 0 |
| Frecuencia | número, entre 50.0 y 70.0 Hz (fuera de eso es un error del equipo) |
| Factor de potencia | número entre 0.0 y 1.0 |
| Tipo de FP | `'A'` (atraso) o `'D'` (adelanto) |
| DATD | número entre 0.0 y 100.0 % |
| Medición | con equipo **Clase A** (IEC 61000-4-30) |

### 5.2 Cumplimiento del Código de Red (`EvaluadorCumplimiento`)

| Parámetro | Límite aplicado | Referencia |
|-----------|-----------------|------------|
| Frecuencia | 59.0 a 61.0 Hz | Rango de operación permanente de los Centros de Carga |
| Factor de potencia | ≥ **0.97 en atraso** (1.0 también cumple) | Vigente desde el 8 de abril de 2026; antes era 0.95 |
| Distorsión armónica total de demanda (DATD) | Depende de la tensión y de Icc/IL (tablas de abajo) | Tablas 2.8.A y 2.8.B |
| Cumplimiento en el periodo | Al menos 95 % de los registros | Medición cinco-minutal para FP y agregación de 10 minutos para armónicos |

**Límites de DATD (%):**

| Icc/IL | ≤ 69 kV (Tabla 2.8.A) | > 69 kV y ≤ 161 kV (Tabla 2.8.B) |
|--------|-----------------------|----------------------------------|
| < 20 | 5.0 | 2.5 |
| 20 a < 50 | 8.0 | 4.0 |
| 50 a < 100 | 12.0 | 6.0 |
| 100 a < 1000 | 15.0 | 7.5 |
| ≥ 1000 | 20.0 | 10.0 |

### 5.3 Importante sobre los valores regulatorios

Este es un **proyecto académico**. Los límites se tomaron de resúmenes técnicos del Código de Red 2.0 y deben
**verificarse contra el texto oficial publicado** antes de cualquier uso real. Están como constantes en
`EvaluadorCumplimiento.java` para actualizarlos fácilmente. Simplificaciones y puntos a confirmar:

- Se evalúa solo la **DATD total** (no las armónicas individuales, ni flicker, ni desbalance).
- El factor de potencia se exige **en atraso**, según el texto consultado; algunas fuentes secundarias mencionan también adelanto.
- Para el FP posterior a abril de 2026, el texto consultado indica cumplimiento del 95 % del tiempo mensual; otras fuentes citan 97 %.
- El rango 59.0–61.0 Hz es el de **operación permanente** de los Centros de Carga, no la banda estrecha de operación normal del sistema.
- La demostración evalúa una **muestra pequeña**, no un mes completo de mediciones.

## 6. Tabla comparativa de tipos (memoria y rango)

| Tipo | Bytes | Rango | Uso en este proyecto |
|------|-------|-------|----------------------|
| `byte` | 1 | -128 a 127 | No se usa |
| `short` | 2 | -32,768 a 32,767 | No se usa |
| `int` | 4 | -2,147,483,648 a 2,147,483,647 | `idMedidor` |
| `long` | 8 | -9.2 × 10¹⁸ a 9.2 × 10¹⁸ | No se usa (desperdicio para un id) |
| `float` | 4 | ±3.4 × 10³⁸, ~7 dígitos | No se usa (ver abajo) |
| `double` | 8 | ±1.8 × 10³⁰⁸, ~15 dígitos | `frecuenciaHz`, `factorPotencia`, `datd`, `tensionKv`, `razonCortoCircuito` |
| `char` | 2 | 0 a 65,535 (Unicode) | `tipoFP` (`'A'` / `'D'`) |
| `boolean` | 1* | `true` / `false` | `claseA` (*el tamaño depende de la JVM) |

**Por qué `double` y no `float`:** `0.95f` guardado como `float` equivale a `0.949999988…`, así que la
comparación `0.95f >= 0.95` da `false`. Con `float`, una lectura justo en el límite se marcaría como
incumplimiento por error de redondeo. Con `double` no ocurre.

**Primitivos vs objetos:** los campos primitivos de un `RegistroCalidad` ocupan 31 bytes (4 + 3×8 + 2 + 1) y
los de un `PuntoConexion`, 16 bytes. Un `double[1000]` ocupa 8,000 bytes de datos contiguos. Un
`RegistroCalidad[1000]` solo guarda 1,000 **referencias**; cada objeto agrega su cabecera y las referencias a
`LocalDateTime` y `PuntoConexion` (el tamaño exacto depende de la JVM). A cambio, el objeto agrupa todos los
datos de una medición y permite validarlos juntos.

## 7. Propiedades de los algoritmos

| Método | Entrada | Salida | Finitud |
|--------|---------|--------|---------|
| `LectorRegistros.parsear` | Línea (puede ser `null`) y lista de errores | `RegistroCalidad` o `null` | 10 campos fijos, cada uno se revisa una vez |
| `ValidadorRegistro.validar` | `RegistroCalidad` (puede ser `null`) | Lista de errores (vacía = válido) | Solo `if` secuenciales |
| `EvaluadorCumplimiento.limiteDATD` | Tensión (kV) e Icc/IL | Límite de DATD (%) | `while` que avanza de 0 a 4 como máximo |
| `EvaluadorCumplimiento.evaluar` | Registro ya validado | Lista de incumplimientos | Tres `if` y una llamada que termina |
| `ColeccionRegistros.agregar` | Registro | `true` / `false` (lleno o `null`) | Una comparación y una asignación |
| `ColeccionRegistros.obtener` | Índice | Registro o `null` | Acceso directo |
| Ciclos de `Main` | 22 líneas / registros guardados | Reporte | Cada `for` avanza hasta un límite fijo |

La **precisión** se logra con constantes y comparaciones concretas. Por ejemplo, `Boolean.parseBoolean("quizas")`
devolvería `false` sin avisar, así que el lector acepta solo `true` o `false`.

## 8. Cómo ejecutar

Requiere **JDK 11 o superior**.

**Desde la terminal** (dentro de la carpeta `src`):

```
javac *.java
java Main                # programa principal
java PruebasCodigoRed    # casos de prueba
```

**Desde IntelliJ IDEA:** abrir la carpeta del proyecto, verificar que `src` esté marcada como *Sources Root* y que
el proyecto tenga un JDK asignado, y ejecutar el `main` de `Main.java` o de `PruebasCodigoRed.java`.

## 9. Resultados esperados

`Main` imprime, en orden: la tabla de tipos, el tipo de cada atributo, la demostración `float` vs `double`, el
contraste de memoria y los tres pasos. La salida completa está en [`docs/salida_main.txt`](docs/salida_main.txt).
El procesamiento es el siguiente:

```
=== PASO 2: VALIDACION DE DATOS Y CUMPLIMIENTO DEL CODIGO DE RED ===
Registro id=1 [CUMPLE]
Registro id=2 [CUMPLE]
Registro id=3 [CUMPLE]
Registro id=4 [CUMPLE]
Registro id=5 [NO CUMPLE] factor de potencia 0.92 menor al minimo 0.97
Registro id=6 [NO CUMPLE] DATD 9.8 % excede el limite 7.5 % (tabla 2.8.B, Icc/IL=250.0)
Registro id=7 [NO CUMPLE] frecuencia fuera del rango permanente [59.0, 61.0] Hz: 61.4
Registro id=8 [NO CUMPLE] factor de potencia en adelanto (0.99): se exige atraso
Registro id=9 [DATO INVALIDO] factor de potencia fuera de [0.0, 1.0]: 1.25
Registro id=10 [DATO INVALIDO] DATD fuera de [0.0, 100.0] %: -2.0
Registro id=11 [DATO INVALIDO] punto de conexion faltante
Registro id=12 [DATO INVALIDO] medicion sin equipo Clase A (IEC 61000-4-30): no valida para reporte
Registro id=0 [DATO INVALIDO] id de medidor debe ser mayor que 0 (llego 0)
Registro id=14 [DATO INVALIDO] tension fuera del alcance del programa (0 < kV <= 161): 230.0
Registro id=15 [DATO INVALIDO] frecuencia no es un numero (NaN)
Registro id=16 [DATO INVALIDO] tipo de FP invalido (use 'A' atraso o 'D' adelanto): 'X'
Registro id=17 [DATO INVALIDO] frecuencia fuera del rango de medicion plausible [50.0, 70.0] Hz: 40.0

=== PASO 3: RESUMEN Y DICTAMEN ===
Lineas procesadas                 : 22
Rechazadas por formato            : 5
Con datos invalidos               : 9
Aptos para el reporte             : 8
  Cumplen todos los requisitos    : 4
  Cumplen factor de potencia      : 6 de 8 (75.0 %)
  Cumplen DATD                    : 7 de 8 (87.5 %)
  Cumplen frecuencia              : 7 de 8 (87.5 %)
Factor de potencia promedio       : 0.978
DATD maxima                       : 11.9 %
Frecuencia minima / maxima        : 59.00 Hz / 61.40 Hz
Periodo (minimo 95 %) factor de potencia : NO CUMPLE
Periodo (minimo 95 %) DATD               : NO CUMPLE

DICTAMEN: NO ENVIAR TODAVIA. Hay 14 registros con formato o datos invalidos; corregirlos antes del reporte.
DICTAMEN: hay incumplimiento en el periodo; se debe preparar el Plan de Trabajo.
```

Las 22 líneas se reparten así: **8 aptas para el reporte** (4 cumplen y 4 no cumplen), **9 con datos inválidos**
y **5 con formato inválido**.

`PruebasCodigoRed` imprime cada caso con su entrada, lo esperado, lo obtenido y el veredicto. El resultado final es:

```
Total de casos: 45 | Pasadas: 45 | Falladas: 0
```

## 10. Casos de prueba

Detalle completo en [`docs/salida_pruebas.txt`](docs/salida_pruebas.txt).

| Tipo de entrada | Casos | Ejemplos |
|-----------------|-------|----------|
| **Cumplen** | 8 | Registro típico; FP justo en 0.97; FP = 1.0; frecuencia justo en 59.0 y 61.0; DATD justo en el límite (12.0 % y 7.5 %); Icc/IL = 20 (cambia de fila) |
| **Válidos que no cumplen** | 9 | FP 0.969 y 0.95; FP en adelanto; frecuencia 58.9 y 61.1; DATD sobre el límite con las dos tablas; Icc/IL = 19.9; tres incumplimientos a la vez |
| **Datos inválidos** | 15 | FP 1.25 y -0.1; DATD -2.0 y 150; punto faltante o con espacios; sin Clase A; id 0; tensión 230 kV y 0; Icc/IL 0; frecuencia NaN y 40 Hz; tipo de FP `'X'` y `'a'` |
| **Formato inválido** | 9 | Línea vacía y nula; faltan campos; FP `0.99x`; id `x`; 30 de febrero; booleano `quizas`; tipo con dos caracteres; varios errores juntos |
| **Contenedor (arreglo)** | 4 | Agregar en un arreglo lleno; agregar `null`; índice fuera de rango; capacidad 0 |

## Autor

Ricardo Santiago Martínez – Estructura de Datos – 10-12-2026
