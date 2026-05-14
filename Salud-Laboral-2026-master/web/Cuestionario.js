// Variables para control de secciones
var contador = 1;
var bandera = 0;
var totalSecciones = parseInt(document.getElementById("total_seccion").textContent);

// Función para mostrar/ocultar el botón de enviar
function actualizarBotonEnviar() {
    const botonEnviar = document.querySelector('div[name="Boton_Env_Resultado"]');
    const subm= document.querySelector('input[type="submit"][value="Enviar respuestas"]');
    if (!botonEnviar) return;

    if (contador === totalSecciones) {
        botonEnviar.style.display = 'flex'; // Mostrar en última sección
        subm.style.display = 'flex'; // Mostrar en última sección
        
    } else {
        botonEnviar.style.display = 'none';  // Ocultar en otras secciones
        subm.style.display = 'none'; // Ocultar en última sección
        
    }
}

const preguntasRelacionadas = {
     2: { // Pregunta de fecha de nacimiento
        preguntaDependiente: 3, // Pregunta de edad que se calculará automáticamente
        tipoCalculo: "edad",
        onCambio: function(edad) {
            // Verificar si la edad es mayor a 65 y aplicar reglas
            manejarCondicionalesPorEdad();
        }
    }
};
function manejarCondicionalesPorEdad() {
    const edad = parseInt(obtenerValorRespuesta(3)) || 0;
    const sexo = obtenerValorRespuesta(4); // Obtener el sexo (Hombre/Mujer/Otro)
    const esMayor65 = edad > 65;
    
    // Pregunta 91: solo para mayores de 65 años
    const preguntaAOcultar = 91;
    if (esMayor65) {
        mostrarPregunta(preguntaAOcultar);
    } else {
        ocultarPregunta(preguntaAOcultar, "NA");
    }
    
    // Sección de próstata (18): solo para hombres mayores de 40 años
    const seccionProstata = 18;
    if (sexo === "Hombre" && edad >= 40) {
        mostrarSeccion(seccionProstata);
        // Limpiar las respuestas al mostrar (por si habían quedado valores previos)
        limpiarSeccion(seccionProstata);
    } else {
        ocultarSeccion(seccionProstata, "NA");
    }
    
    // Pregunta 92: value=5 si edad entre 45-64, value=0 en otros casos
    const opcionP92 = (edad >= 45 && edad <= 64) ? "5" : "0";
    const radioP92 = document.querySelector(`input[name="P_92"][value="${opcionP92}"]`);
    if (radioP92) {
        radioP92.checked = true;
    }
    
    // Pregunta 93: value=9 si edad >=65, value=0 en otros casos
    const opcionP93 = (edad >= 65) ? "9" : "0";
    const radioP93 = document.querySelector(`input[name="P_93"][value="${opcionP93}"]`);
    if (radioP93) {
        radioP93.checked = true;
    }
}

function limpiarSeccion(seccionId) {
    const seccionElement = document.getElementById(seccionId.toString());
    if (!seccionElement) return;
    
    // Obtener todas las preguntas dentro de esta sección
    const preguntas = seccionElement.querySelectorAll('[data-pregunta-id]');
    
    preguntas.forEach(preguntaElement => {
        const preguntaId = preguntaElement.getAttribute('data-pregunta-id');
        limpiarPregunta(preguntaId); // Usar la función existente para limpiar
    });
}


function clasificarPresionArterial() {
    // Obtener valores de la pregunta 193
    const sistolica = parseFloat(document.getElementById('P_193_sist').value) || 0;
    const diastolica = parseFloat(document.getElementById('P_193_diast').value) || 0;

    // Clasificar según los estándares médicos
    let clasificacion = "";
    
     if (sistolica > 180 || diastolica > 120) {
        clasificacion = "Crisis Hipertensiva";
    } else if (sistolica >= 140 || diastolica >= 90) {
        clasificacion = "Hipertensión Nivel 2";
    } else if ((sistolica >= 130 && sistolica < 140) || (diastolica >= 80 && diastolica < 90)) {
        clasificacion = "Hipertensión Nivel 1";
    } else if (sistolica >= 120 && sistolica < 130 && diastolica < 80) {
        clasificacion = "Elevada";
    } else if (sistolica < 120 && diastolica < 80) {
        clasificacion = "Normal";
    }

    // Asignar la clasificación a la pregunta 88
    const campoClasificacion = document.getElementById('P_194');
    if (campoClasificacion) {
        campoClasificacion.value = clasificacion;
    }
}
function calcularPromedioPresion() {
    // Obtener valores de las primeras dos tomas
    const sist1 = parseFloat(document.getElementById('P_84_sist').value) || 0;
    const diast1 = parseFloat(document.getElementById('P_84_diast').value) || 0;
    const sist2 = parseFloat(document.getElementById('P_192_sist').value) || 0;
    const diast2 = parseFloat(document.getElementById('P_192_diast').value) || 0;

    
    // Calcular promedios
    const promSist = Math.round((sist1 + sist2) / 2);
    const promDiast = Math.round((diast1 + diast2) / 2);
    
    // Asignar valores a la tercera toma
    document.getElementById('P_193_sist').value = promSist;
    document.getElementById('P_193_diast').value = promDiast;
    
    clasificarPresionArterial();
}
const preguntasConMascaraDecimal = [
    { id: 'P_81', ejemplo: "Ej. 72.5 (kg)" },      // Peso
    { id: 'P_82', ejemplo: "Ej. 1.75 (m)" },       // Talla
    { id: 'P_90', ejemplo: "Ej. 85.5 (cm)" },      // Medida de cintura
    { id: 'P_194', ejemplo:"100 (mg/dl)"}, // Glucemia
    { id: 'P_203', ejemplo: "Ej. 180.2 (mg/dL)" }, // Colesterol
    { id: 'P_204', ejemplo: "Ej. 150.5 (mg/dL)" }, // Triglicéridos
    { id: 'P_205', ejemplo: "Ej. 100.3 (mg/dL)" }, // Colesterol LDL
    { id: 'P_206', ejemplo: "Ej. 45.8 (mg/dL)" },  // Colesterol HDL
    { id: 'P_195', ejemplo: "Ej. 95.7 (mg/dL)" },  // Glucosa
    { id: 'P_222', ejemplo:"Ej 34.6 °C"} //Temperatura
    
];
const preguntasConMascaraEntero=[
    {id: 'P_197', ejemplo: "70 lpm"},  // Pulso
    {id: 'P_199', ejemplo: "90%"}, // Saturacion de Oxigeno 
    {id: 'P_221', ejemplo: "15 rpm"}
];
function configurarMascarasEnteros(){
     preguntasConMascaraEntero.forEach(pregunta => {
        const campo = document.getElementById(pregunta.id);
        if (campo) {
            configurarMascaraEntero(campo, pregunta.ejemplo);
        }
    });
}
function configurarMascarasDecimales() {
    preguntasConMascaraDecimal.forEach(pregunta => {
        const campo = document.getElementById(pregunta.id);
        if (campo) {
            configurarMascaraDecimal(campo, pregunta.ejemplo);
            
            // Eventos especiales para peso y talla (IMC)
            if (pregunta.id === 'P_81' || pregunta.id === 'P_82') {
                campo.addEventListener('input', calcularIMC);
                campo.addEventListener('change', calcularIMC);
            }
        }
    });
}
function configurarMascaraEntero(campo, ejemplo) {
    if (!campo) return;

    // Configurar placeholder
    campo.placeholder = ejemplo;
    
    // Manejar el evento focus
    campo.addEventListener('focus', function() {
        if (!this.value) this.placeholder = ejemplo;
        this.style.borderColor = ''; // Limpiar indicador de error
    });
    
    // Manejar el evento input
    campo.addEventListener('input', function() {
        // Limpiar el valor y permitir solo números (sin puntos ni comas)
        let valor = this.value.replace(/[^0-9]/g, '');
        this.value = valor;
        
        // Calcular IMC en tiempo real (si es necesario)
        // calcularIMC(); // Descomenta si necesitas esta funcionalidad
    });
    
    // Manejar el evento blur para dar formato final
    campo.addEventListener('blur', function() {
        if (this.value) {
            // Convertir a número y formatear sin decimales
            const valorNumerico = parseInt(this.value);
            if (!isNaN(valorNumerico)) {
                this.value = valorNumerico.toLocaleString('es-MX', {
                    minimumFractionDigits: 0,
                    maximumFractionDigits: 0
                });
            }
        }
    });
}
// Función para aplicar máscara a campos numéricos con decimales
function configurarMascaraDecimal(campo, ejemplo) {
    if (!campo) return;

    // Configurar placeholder
    campo.placeholder = ejemplo;
    
    // Manejar el evento focus
    campo.addEventListener('focus', function() {
        if (!this.value) this.placeholder = ejemplo;
        this.style.borderColor = ''; // Limpiar indicador de error
    });
    
    // Manejar el evento input
    campo.addEventListener('input', function() {
        // Limpiar el valor y permitir solo números, un punto o coma decimal
        let valor = this.value.replace(/[^0-9,.]/g, '')
                            .replace(/(\..*)\./g, '$1')  // Solo un punto
                            .replace(/(,.*),/g, '$1');   // Solo una coma
        
        // Reemplazar coma por punto para consistencia interna
        valor = valor.replace(',', '.');
        
        // Si hay más de un decimal, eliminar extras
        const partes = valor.split('.');
        if (partes.length > 2) {
            valor = partes[0] + '.' + partes[1];
        }
        
        // Limitar a 2 decimales
        if (partes.length === 2 && partes[1].length > 2) {
            valor = partes[0] + '.' + partes[1].substring(0, 2);
        }
        
        this.value = valor;
        
        // Calcular IMC en tiempo real
        calcularIMC();
    });
    
    // Manejar el evento blur para dar formato final
    campo.addEventListener('blur', function() {
        if (this.value) {
            // Convertir a número y formatear con 2 decimales
            const valorNumerico = parseFloat(this.value.replace(',', '.'));
            if (!isNaN(valorNumerico)) {
                this.value = valorNumerico.toLocaleString('es-MX', {
                    minimumFractionDigits: 0,
                    maximumFractionDigits: 2
                });
            }
        }
    });
}

// Función de cálculo de IMC mejorada
function calcularIMC() {
    // Obtener y limpiar valores
    const peso = parseFloat(document.getElementById('P_81')?.value.replace(',', '.') || 0);
    const talla = parseFloat(document.getElementById('P_82')?.value.replace(',', '.') || 0);
    
    // Validación visual
    const marcarError = (campo, esError) => {
        if (campo) campo.style.borderColor = esError ? '#ff4444' : '';
    };
    
    marcarError(document.getElementById('P_81'), isNaN(peso) || peso <= 0);
    marcarError(document.getElementById('P_82'), isNaN(talla) || talla <= 0);
    
    // Calcular solo si los valores son válidos
    const campoIMC = document.getElementById('P_83');
    if (campoIMC) {
        if (peso > 0 && talla > 0) {
            const imc = peso / (talla * talla);
            campoIMC.value = imc.toLocaleString('es-MX', {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            });
            
            clasificarIMC();
        } else {
            campoIMC.value = "";
        }
    }
}

function clasificarIMC() {
    // Obtener valores necesarios
    const edad = parseInt(obtenerValorRespuesta(3)) || 0;
    const sexo = obtenerTextoRespuesta(document.querySelector('input[name="P_4"]:checked'));
    const imc = parseFloat(document.getElementById('P_83')?.value.replace(',', '.') || 0);

    // Validar que tenemos todos los datos necesarios
    if (edad === 0 || !sexo || imc === 0) return;

    // Determinar la clasificación según los parámetros
    let clasificacion = "";

    if (edad >= 20) {
        if (imc >= 18.5 && imc <25) {
            clasificacion = "0";
        } else if (imc >= 25 && imc < 30) {
            clasificacion = "5";
        } else if (imc >= 30) {
            clasificacion = "10";
        }
    } else if (edad === 19) {
        if (sexo === "Mujer") {
            if (imc >= 21.4 && imc <25) {
                clasificacion = "0";
            } else if (imc >= 25 && imc < 29.7) {
                clasificacion = "5";
            } else if (imc >= 29.7) {
                clasificacion = "10";
            }
        } else { // Hombre
            if (imc >= 22.2 && imc < 25.4) {
                clasificacion = "0";
            } else if (imc >= 25.4 && imc < 29.7) {
                clasificacion = "5";
            } else if (imc >= 29.7) {
                clasificacion = "10";
            }
        }
    } else if (edad === 18) {
        if (sexo === "Mujer") {
            if (imc >= 21.3 && imc < 24.8) {
                clasificacion = "0";
            } else if (imc >= 24.8 && imc < 29.5) {
                clasificacion = "5";
            } else if (imc >= 29.5) {
                clasificacion = "10";
            }
        } else { // Hombre
            if (imc >= 21.7 && imc < 24.9) {
                clasificacion = "0";
            } else if (imc >= 24.9 && imc < 29.2) {
                clasificacion = "5";
            } else if (imc >= 29.2) {
                clasificacion = "10";
            }
        }
    }

    // Asignar la clasificación a la pregunta 89 (radio buttons)
    if (clasificacion) {
        const radioClasificacion = document.querySelector(`input[name="P_89"][value="${clasificacion}"]`);
        if (radioClasificacion) {
            radioClasificacion.checked = true;
        }
    }
}

// Función para generar el folio automático
function generarFolioAutomatico() {
    const nombre = obtenerValorRespuesta(1);
    const fechaNacimiento = obtenerValorRespuesta(2);
    
    if (!nombre || !fechaNacimiento) return;
    
    // Procesar el nombre: obtener primeras letras de cada palabra en mayúsculas
    const iniciales = nombre.split(' ')
        .filter(palabra => palabra.trim().length > 0)
        .map(palabra => palabra[0].toUpperCase())
        .join('');
    
    // Procesar la fecha: convertir de formato AAAA-MM-DD a DDMMAA
    let fechaFormateada = '';
    try {
        // Dividir la fecha en partes
        const [anio, mes, dia] = fechaNacimiento.split('-');
        
        // Validar que tengamos todas las partes
        if (!dia || !mes || !anio) {
            console.error('Formato de fecha incorrecto');
            return;
        }
        
        // Formatear a DDMMAA (2 dígitos para día y mes, 2 últimos dígitos del año)
        fechaFormateada = dia.padStart(2, '0') + 
                          mes.padStart(2, '0') + 
                          anio.slice(-2);
        
    } catch (e) {
        console.error('Error al formatear fecha:', e);
        return;
    }
    
    // Combinar para formar el folio
    const folio = iniciales + fechaFormateada;
    
    // Asignar el valor al campo del folio (pregunta 8)
    const campoFolio = document.querySelector('input[id="P_8"][type="text"]');
    if (campoFolio) {
        campoFolio.value = folio;
        
        // Hacer el campo de solo lectura
        campoFolio.readOnly = true;
        campoFolio.style.backgroundColor = "#f0f0f0";
        campoFolio.style.color = "#666";
        campoFolio.style.cursor = "not-allowed";
    } else {
        console.error('No se encontró el campo P_8');
    }
}

function manejarOtroInput(elemento) {
    const otroContainer = document.getElementById('otroContainer');
    const otroInput = document.getElementById('otroInput');
    
    if (elemento.value === "Otro") {
        otroContainer.style.display = 'block';
        otroInput.required = true;
        
        // Disparar validación cuando se escribe en el campo "Otro"
        otroInput.addEventListener('input', function() {
            elemento.value = this.value.trim() || "Otro";
            // Forzar validación de la pregunta
            const preguntaElement = elemento.closest('[data-pregunta-id]');
            if (preguntaElement) {
                validarPregunta(preguntaElement);
            }
        });
    } else {
        otroContainer.style.display = 'none';
        otroInput.required = false;
        otroInput.value = '';
    }
    
    // Forzar validación al cambiar la selección
    const preguntaElement = elemento.closest('[data-pregunta-id]');
    if (preguntaElement) {
        validarPregunta(preguntaElement);
    }
}

// Objeto con las reglas de salto condicional
const saltosCondicionales = {
    21: { // ¿Faltó al trabajo en los últimos 12 meses?
        respuestasSaltar: ["No", "No Aplica"],
        preguntasADeshabilitar: [22, 23, 24],
        valorPorDefecto: "0"
    },
    46: { // ¿Ha tenido tos en el último año?
        respuestasSaltar: ["No"],
        preguntasAOcultar: [47, 48],
        valorPorDefecto: "NA",
        preguntasADestino: [49]
    },
    60: { // ¿Ha tenido dolor de cabeza más de dos veces por mes?
        respuestasSaltar: ["No"],
        preguntasAOcultar: [61, 62, 63, 64, 65],
        valorPorDefecto: "NA",
        preguntasADestino: [66]
    },
    72: { // ¿Usted fuma tabaco o cigarrillos electrónicos?
        respuestasSaltar: ["No"],
        preguntasAOcultar: [73, 74, 75, 76, 77, 78, 79, 80],
        valorPorDefecto: "NA"
    },
    120: { // ¿Utiliza pedales u otros mecanismos con los pies o las rodillas?
        respuestasSaltar: ["No"],
        preguntasAOcultar: [121, 122],
        valorPorDefecto: "NA",
        preguntasADestino: [123]
    },
    124: { // ¿Para trabajar permanece sentado?
        respuestasSaltar: ["No"],
        preguntasAOcultar: [125, 126],
        valorPorDefecto: "NA"
    },
    128: { // Problemas para escuchar
        respuestasSaltar: ["No"],
        preguntasADeshabilitar: [129],
        valorPorDefecto: "No Aplica"
    },
    130: { // Problemas para ver
        respuestasSaltar: ["No"],
        preguntasADeshabilitar: [131],
        valorPorDefecto: "No Aplica"
    },
    133: { // ¿Necesita apoyo para escuchar?
        respuestasSaltar: ["No"],
        preguntasADeshabilitar: [134, 135],
        valorPorDefecto: "No Aplica"
    },
    136: { // ¿Necesita apoyo para ver?
        respuestasSaltar: ["No"],
        preguntasADeshabilitar: [137, 138],
        valorPorDefecto: "No Aplica"
    },
    139: { // ¿Con qué frecuencia consume alguna bebida alcohólica?
        respuestasSaltar: ["Nunca"],
        preguntasAOcultar: [140, 141, 142, 143, 144, 145, 146],
        valorPorDefecto: "NA",
        preguntasADestino: [147]
    },
    141: { 
    // Eliminamos respuestasSaltar para que no salte solo por "Nunca"
    preguntasAOcultar: [142, 143, 144, 145, 146],
    valorPorDefecto: "NA",
    condicionAdicional: function() {
        const respuesta140 = parseInt(obtenerValorRespuesta(140)) || 0;
        const respuesta141 = parseInt(obtenerValorRespuesta(141)) || 0;
        return (respuesta140 + respuesta141) === 0; // Saltar si la suma es 0
    },
    preguntasADestino: [147]
},
    158: { // ¿Conoce algún programa de salud que se aplique en su empresa?
        respuestasSaltar: ["No"],
        preguntasAOcultar: [159],
        valorPorDefecto: "NA"
    },
    177: {
    preguntasAOcultar: [178, 179, 180, 181, 182],
    valorPorDefecto: "NA",
    condicionAdicional: function() {
        // Solo contar respuestas de las preguntas anteriores, no incluir la actual (177)
        const respuestasPositivas = contarRespuestasPositivas([174, 175, 176]);
        return respuestasPositivas < 2;
    }
},
    186: { // ¿Se ha sentido usted desesperanzado, sin esperanzas?
        respuestasSaltar: ["No"],
        preguntasAOcultar: [187, 188, 189, 190, 191],
        valorPorDefecto: "NA",
        condicionAdicional: function() {
            const respuesta187 = obtenerValorRespuesta(183) === "1";
            const respuesta188 = obtenerValorRespuesta(184) === "1";
            const respuesta189 = obtenerValorRespuesta(185) === "1";
            return !(respuesta187 || respuesta188 || respuesta189);
        }
    },
    202: { // Prueba de Lipidos
        respuestasSaltar: ["No"],
        preguntasAOcultar: [203,204,205,206],
        valorPorDefecto: "NA"
    },
    207:{ //Prueba de VIH
        respuestasSaltar:["No"],
        preguntasAOcultar:[208],
        valorPorDefecto: "NA"
    },
    209:{ //Prueba de Sifilis
        respuestasSaltar:["No"],
        preguntasAOcultar:[210],
        valorPorDefecto: "NA"
    },
    216: { // Prueba de antígeno prostático
        respuestasSaltar: ["No"],
        preguntasAOcultar: [217],
        valorPorDefecto: "NA"
    },
        4: {
            manejarCambioPersonalizado: function(valor) {
                const edad = parseInt(obtenerValorRespuesta(3)) || 0;

                // Ocultar todas las preguntas/secciones de género primero
                ocultarPregunta(87, "NA");
                ocultarSeccion(18, "NA");

                // Mostrar según el género seleccionado y la edad
                if (valor === "Mujer") {
                    mostrarPregunta(87); // Pregunta específica de mujeres
                } else if (valor === "Hombre") {
                    if (edad >= 40) {
                        mostrarSeccion(18); // Mostrar sección de próstata solo para hombres >=40
                    } else {
                        ocultarSeccion(18, "NA"); // Ocultar para hombres jóvenes
                    }
                }
                // "Otro" puede manejarse según necesites
            }
        },
        manejarCambio: function(valor) {
            const config = this.respuestas[valor] || {};
            
            // Ocultar/mostrar preguntas según corresponda
            if (config.preguntasAOcultar) {
                config.preguntasAOcultar.forEach(id => {
                    ocultarPregunta(id, "0");
                });
            }
            
            if (config.preguntasAMostrar) {
                config.preguntasAMostrar.forEach(id => {
                    mostrarPregunta(id);
                });
            }
            
            // Ocultar/mostrar secciones según corresponda
            if (config.seccionesAOcultar) {
                config.seccionesAOcultar.forEach(id => {
                    ocultarSeccion(id, "NA");
                });
            }
            
            if (config.seccionesAMostrar) {
                config.seccionesAMostrar.forEach(id => {
                    mostrarSeccion(id);
                });
            }
            
            // Si es "Otro", mostrar todas las preguntas y secciones de género
            if (config.mostrarTodas) {
                const todasPreguntasGenero = [/* IDs de todas las preguntas específicas de género */];
                todasPreguntasGenero.forEach(id => {
                    mostrarPregunta(id);
                });
                
                const todasSeccionesGenero = [/* IDs de todas las secciones específicas de género */];
                todasSeccionesGenero.forEach(id => {
                    mostrarSeccion(id);
                });
            }
        }
};

// Función para contar respuestas positivas
function contarRespuestasPositivas(idsPreguntas) {
    let count = 0;
    idsPreguntas.forEach(id => {
        const respuesta = obtenerValorRespuesta(id);
        if (respuesta === "1" || respuesta === "Si") {
            count++;
        }
    });
    return count;
}

// Función para ocultar una sección completa y asignar valor por defecto a sus preguntas
// Función para ocultar una sección completa y asignar valor por defecto a sus preguntas
function ocultarSeccion(seccionId, valorPorDefecto) {
    const seccionElement = document.getElementById(seccionId.toString());
    if (!seccionElement) {
        console.error(`No se encontró la sección con ID ${seccionId}`);
        return;
    }

    // Primero limpiar todas las preguntas de la sección
    limpiarSeccion(seccionId);
    
    // Luego ocultar la sección visualmente
    seccionElement.style.display = 'none';
    
    // Finalmente asignar valores por defecto si se especificó
    if (valorPorDefecto !== undefined && valorPorDefecto !== "") {
        const preguntas = seccionElement.querySelectorAll('[data-pregunta-id]');
        preguntas.forEach(preguntaElement => {
            const preguntaId = preguntaElement.getAttribute('data-pregunta-id');
            asignarValorPorDefecto(preguntaId, valorPorDefecto);
        });
    }
    
    console.log(`Sección ${seccionId} oculta - Valores establecidos a ${valorPorDefecto}`);
}


// Función para mostrar una sección completa y resetear las respuestas
function mostrarSeccion(seccionId) {
    const seccionElement = document.getElementById(seccionId);
    if (seccionElement) {
        seccionElement.style.display = 'block';
        
        // Resetear todos los inputs de radio dentro de esta sección
        const radioInputs = seccionElement.querySelectorAll('input[type="radio"]');
        radioInputs.forEach(input => {
            input.checked = false;
        });
    }
}

// Función para deshabilitar campos dependientes
function deshabilitarCampos(preguntaId, valorPorDefecto) {
    const preguntaElement = document.querySelector(`[data-pregunta-id="${preguntaId}"]`);
    if (!preguntaElement) return;

    const inputs = preguntaElement.querySelectorAll('input[type="text"], input[type="number"], input[type="date"], textarea, select');
    
    inputs.forEach(input => {
        // En lugar de disabled, usar readonly para que los valores se envíen
        input.readOnly = true;
        input.value = valorPorDefecto;
        input.style.backgroundColor = "#f0f0f0"; // Gris claro
        input.style.color = "#a0a0a0";
    });
}

// Función para deshabilitar campos dependientes 
function deshabilitarCampos(preguntaId, valorPorDefecto) {
    const preguntaElement = document.querySelector(`[data-pregunta-id="${preguntaId}"]`);
    if (!preguntaElement) return;

    const inputs = preguntaElement.querySelectorAll('input[type="text"], input[type="number"], input[type="date"], textarea, select');
    
    inputs.forEach(input => {
        // En lugar de disabled, usar readonly para que los valores se envíen
        input.readOnly = true;
        input.value = valorPorDefecto;
        input.style.backgroundColor = "#f0f0f0"; // Gris claro
        input.style.color = "#a0a0a0";
    });
}

// Función para habilitar campos dependientes 
function habilitarCampos(preguntaId) {
    const preguntaElement = document.querySelector(`[data-pregunta-id="${preguntaId}"]`);
    if (!preguntaElement) return;

    const inputs = preguntaElement.querySelectorAll('input[type="text"], input[type="number"], input[type="date"], textarea, select');
    
    inputs.forEach(input => {
        // Quitar readonly y limpiar el valor
        input.readOnly = false;
        input.value = ""; // Limpiar el valor cuando se habilita
        input.style.backgroundColor = "";
        input.style.color = "";
    });
}

// Función principal que maneja los cambios en las respuestas
function manejarCambioRespuesta(elemento) {
    // 1. Obtener el ID de la pregunta
    let preguntaId;
    const preguntaElement = elemento.closest('[data-pregunta-id]');
    
    if (preguntaElement) {
        preguntaId = parseInt(preguntaElement.getAttribute('data-pregunta-id'));
    } else {
        const idParts = elemento.id.split('_');
        if (idParts.length > 1 && !isNaN(idParts[1])) {
            preguntaId = parseInt(idParts[1]);
        }
    }
    
    if (!preguntaId) return;
    
    // 2. Generar folio automático si es nombre o fecha nacimiento
    if (preguntaId === 1 || preguntaId === 2) {
        generarFolioAutomatico();
    }
    
    // 3. Manejar campos relacionados (como fecha nacimiento -> edad)
    if (preguntasRelacionadas[preguntaId]) {
        const valor = elemento.value;
        manejarCamposRelacionados(preguntaId, valor);
    }
    
    // 4. Obtener reglas de salto condicional para esta pregunta
    const reglasSalto = saltosCondicionales[preguntaId];
    if (!reglasSalto) return;
    
    // 5. Determinar si debe saltar/seguir
    const respuestaActual = obtenerTextoRespuesta(elemento);
    let debeSaltar = false;
    
    if (reglasSalto.respuestasSaltar) {
        debeSaltar = reglasSalto.respuestasSaltar.includes(respuestaActual);
    }
    
    if (reglasSalto.condicionAdicional) {
        debeSaltar = debeSaltar || reglasSalto.condicionAdicional();
    }

    // 6. Limpiar todas las preguntas afectadas por este salto condicional
    if (reglasSalto.preguntasAOcultar) {
        reglasSalto.preguntasAOcultar.forEach(preguntaId => {
            limpiarPregunta(preguntaId);
        });
    }
    
    if (reglasSalto.preguntasADeshabilitar) {
        reglasSalto.preguntasADeshabilitar.forEach(preguntaId => {
            limpiarPregunta(preguntaId);
        });
    }

    // 7. Aplicar lógica de mostrar/ocultar según corresponda
    if (debeSaltar) {
        // Ocultar/deshabilitar preguntas
        if (reglasSalto.preguntasAOcultar) {
            reglasSalto.preguntasAOcultar.forEach(preguntaAOcultar => {
                ocultarPregunta(preguntaAOcultar, reglasSalto.valorPorDefecto);
            });
        }
        
        if (reglasSalto.preguntasADeshabilitar) {
            reglasSalto.preguntasADeshabilitar.forEach(preguntaId => {
                deshabilitarCampos(preguntaId, reglasSalto.valorPorDefecto);
            });
        }
        
        // Mostrar preguntas de destino si existen
        if (reglasSalto.preguntasADestino) {
            reglasSalto.preguntasADestino.forEach(preguntaId => {
                mostrarPregunta(preguntaId);
            });
        }
    } else {
        // Mostrar/habilitar preguntas
        if (reglasSalto.preguntasAOcultar) {
            reglasSalto.preguntasAOcultar.forEach(preguntaAOcultar => {
                mostrarPregunta(preguntaAOcultar);
            });
        }
        
        if (reglasSalto.preguntasADeshabilitar) {
            reglasSalto.preguntasADeshabilitar.forEach(preguntaId => {
                habilitarCampos(preguntaId);
            });
        }
    }
    
    // 8. Manejo especial para preguntas con seguimiento
    if (reglasSalto.manejarCambiosEn) {
        reglasSalto.manejarCambiosEn.forEach(pId => {
            const elem = document.querySelector(`input[name="P_${pId}"]:checked`);
            if (elem) manejarCambioRespuesta(elem);
        });
    }
    if (reglasSalto.manejarCambioPersonalizado) {
        reglasSalto.manejarCambioPersonalizado(respuestaActual);
    }
}


// Función para limpiar completamente una pregunta
function limpiarPregunta(preguntaId) {
    const preguntaElement = document.querySelector(`[data-pregunta-id="${preguntaId}"]`);
    if (!preguntaElement) return;

    // 1. Radios y checkboxes
    const radiosCheckboxes = preguntaElement.querySelectorAll(
        'input[type="radio"], input[type="checkbox"]'
    );
    radiosCheckboxes.forEach(input => {
        input.checked = false;
    });

    // 2. Selects
    const selects = preguntaElement.querySelectorAll('select');
    selects.forEach(select => {
        select.selectedIndex = 0;
        select.value = '';
    });

    // 3. Inputs de texto, número, fecha
    const inputs = preguntaElement.querySelectorAll(
        'input[type="text"], input[type="number"], input[type="date"], textarea'
    );
    inputs.forEach(input => {
        // No limpiar campos readonly (como folio, edad calculada, etc.)
        if (!input.readOnly) {
            input.value = '';
        }
    });

    // 4. Campos especiales (como presión arterial)
    if (preguntaId === 84 || preguntaId === 192 || preguntaId === 193) {
        document.getElementById(`${preguntaId}_sist`).value = '';
        document.getElementById(`${preguntaId}_diast`).value = '';
    }
}

// Función para obtener el texto de la respuesta seleccionada
function obtenerTextoRespuesta(elemento) {
    if (elemento.type === 'radio' || elemento.type === 'checkbox') {
        const label = document.querySelector(`label[for="${elemento.id}"]`);
        return label ? label.textContent.trim() : elemento.value;
    } else if (elemento.tagName === 'SELECT') {
        return elemento.options[elemento.selectedIndex].text.trim();
    }
    return elemento.value;
}

// Función para ocultar una pregunta y asignar valor por defecto
function ocultarPregunta(preguntaId, valorPorDefecto) {
    const preguntaElement = document.querySelector(`[data-pregunta-id="${preguntaId}"]`);
    if (preguntaElement) {
        preguntaElement.style.display = 'none';
        if (valorPorDefecto !== undefined && valorPorDefecto !== "") {
            asignarValorPorDefecto(preguntaId, valorPorDefecto);
        }
    }
}

// Función auxiliar para mostrar preguntas
function mostrarPregunta(preguntaId) {
    const preguntaElement = document.querySelector(`[data-pregunta-id="${preguntaId}"]`);
    if (preguntaElement) {
        preguntaElement.style.display = 'block';
    }
}

// Función para asignar valor por defecto
function asignarValorPorDefecto(preguntaId, valor) {
    const preguntaElement = document.querySelector(`[data-pregunta-id="${preguntaId}"]`);
    if (!preguntaElement) return;

    const inputs = preguntaElement.querySelectorAll('input[type="radio"], input[type="checkbox"], select, input[type="number"], input[type="text"], input[type="date"]');
    
    inputs.forEach(input => {
        if (input.type === 'radio' || input.type === 'checkbox') {
            input.checked = (input.value === valor);
        } else if (input.tagName === 'SELECT') {
            input.value = valor;
        } else {
            input.value = valor;
        }
    });
}

// Función para obtener el valor numérico de una respuesta
function obtenerValorRespuesta(preguntaId) {
    const preguntaElement = document.querySelector(`[data-pregunta-id="${preguntaId}"]`);
    if (!preguntaElement) return "0";
    
    // Para radios
    const radioSeleccionado = preguntaElement.querySelector('input[type="radio"]:checked');
    if (radioSeleccionado) {
        return radioSeleccionado.value || "0";
    }
    
    // Para selects
    const select = preguntaElement.querySelector('select');
    if (select && select.value) {
        return select.value;
    }
    
    // Para otros tipos de input
    const input = preguntaElement.querySelector('input[type="number"], input[type="text"], input[type="date"]');
    if (input && input.value) {
        return input.value;
    }
    
    return "0";
}

// Funciones de navegación entre secciones
function SiguientePregunta() {
    //Validar si se pueden mover a la siguiente sección
    if (!validarSeccionActual()) {
        alert("Por favor complete todas las preguntas requeridas antes de continuar");
        return;
    }
    guardarEnLocalStorage();
    document.getElementById(contador).hidden = true;
    contador++;
    document.getElementById(contador).hidden = false;
    
    if(contador > 1){
        document.getElementById("Anterior").hidden = false;
        var botonMenu = document.getElementById("Menu");
        botonMenu.setAttribute("hidden", true);
    }
    
    if(contador === totalSecciones){
        var boton = document.getElementById("Siguiente");
        boton.setAttribute("hidden", true);
        bandera = 1;
    }
    
    // Actualizar visibilidad del botón de enviar
    actualizarBotonEnviar();
    
    window.scrollTo(0, 0);
}

function validarSeccionActual() {
    const seccionActual = document.getElementById(contador);
    if (!seccionActual) return false;

    // Obtener todas las preguntas visibles y no readonly de la sección actual
    const preguntas = seccionActual.querySelectorAll('[data-pregunta-id]');
    let todasValidas = true;

    preguntas.forEach(preguntaElement => {
        const preguntaId = preguntaElement.getAttribute('data-pregunta-id');
        
        // Saltar preguntas ocultas
        if (preguntaElement.style.display === 'none') {
            return;
        }

        // Validar según el tipo de pregunta
        const esValida = validarPregunta(preguntaElement);
        if (!esValida) {
            resaltarError(preguntaElement);
            todasValidas = false;
        } else {
            limpiarError(preguntaElement);
        }
    });

    return todasValidas;
}

function validarPregunta(preguntaElement) {
    // 1. Verificar si hay radios en la pregunta (incluyendo la opción "Otro")
    const todosRadios = preguntaElement.querySelectorAll('input[type="radio"]');
    
    if (todosRadios.length > 0) {
        let radioSeleccionado = false;
        let otroSeleccionadoYValido = false;
        
        // Verificar si algún radio está seleccionado
        todosRadios.forEach(radio => {
            if (radio.checked) {
                radioSeleccionado = true;
                
                // Si es el radio "Otro", verificar que el campo de texto tenga contenido
                if (radio.value === "Otro") {
                    const campoOtro = preguntaElement.querySelector('#otroInput');
                    otroSeleccionadoYValido = campoOtro && campoOtro.value.trim() !== '';
                }
            }
        });
        
        // La pregunta es válida si:
        // - Hay un radio seleccionado Y
        //   - No es "Otro" O
        //   - Es "Otro" y el campo tiene contenido
        if (!radioSeleccionado || (radioSeleccionado && !otroSeleccionadoYValido && 
            preguntaElement.querySelector('input[type="radio"][value="Otro"]:checked'))) {
            return false;
        }
    }

    // 2. Checkboxes (opcionales, siempre válidos)
    const checkboxes = preguntaElement.querySelectorAll('input[type="checkbox"]');
    if (checkboxes.length > 0) {
        return true;
    }

    // 3. Inputs de texto/número (no readonly y no vacíos)
    const inputs = preguntaElement.querySelectorAll('input[type="text"], input[type="number"], textarea');
    for (const input of inputs) {
        // Ignorar el campo "Otro" si no está visible
        const esCampoOtro = input.id === 'otroInput';
        const otroVisible = preguntaElement.querySelector('#otroContainer')?.style.display !== 'none';
        
        if (!input.readOnly && input.value.trim() === '' && !(esCampoOtro && !otroVisible)) {
            return false;
        }
    }

    // 4. Selects (no readonly y con valor seleccionado)
    const selects = preguntaElement.querySelectorAll('select');
    for (const select of selects) {
        if (!select.readOnly && (!select.value || select.value === '')) {
            return false;
        }
    }

    return true;
}

function resaltarError(preguntaElement) {
    // Estilo para la pregunta
    preguntaElement.style.border = "1px solid #ff4444";
    preguntaElement.style.padding = "10px";
    preguntaElement.style.borderRadius = "4px";
    
    // Verificar si es un caso de radio no seleccionado
    const radios = preguntaElement.querySelectorAll('input[type="radio"]');
    const algunRadioSeleccionado = Array.from(radios).some(radio => radio.checked);
    
    if (!algunRadioSeleccionado) {
        // Resaltar todos los radios si ninguno está seleccionado
        radios.forEach(radio => {
            const label = document.querySelector(`label[for="${radio.id}"]`);
            if (label) {
                label.style.color = '#ff4444';
            }
        });
    }
    
    // Verificar si es un caso de "Otro" no completado
    const radioOtro = preguntaElement.querySelector('input[type="radio"][value="Otro"]:checked');
    const campoOtro = preguntaElement.querySelector('#otroInput');
    
    if (radioOtro && campoOtro && campoOtro.value.trim() === '') {
        campoOtro.style.borderColor = '#ff4444';
        campoOtro.placeholder = "¡Este campo es requerido!";
    }

    // Mensaje de error
    let errorSpan = preguntaElement.querySelector('.error-message');
    if (!errorSpan) {
        errorSpan = document.createElement('span');
        errorSpan.className = 'error-message';
        errorSpan.style.color = '#ff4444';
        errorSpan.style.fontSize = '0.8em';
        errorSpan.style.marginTop = '5px';
        errorSpan.textContent = 'Esta pregunta es requerida';
        preguntaElement.appendChild(errorSpan);
    } else {
        errorSpan.style.display = 'block';
    }
}

function limpiarError(preguntaElement) {
    preguntaElement.style.border = "";
    preguntaElement.style.padding = "";
    
    // Limpiar estilo de los radios
    const radios = preguntaElement.querySelectorAll('input[type="radio"]');
    radios.forEach(radio => {
        const label = document.querySelector(`label[for="${radio.id}"]`);
        if (label) {
            label.style.color = '';
        }
    });
    
    // Limpiar estilo del campo "Otro" si existe
    const campoOtro = preguntaElement.querySelector('#otroInput');
    if (campoOtro) {
        campoOtro.style.borderColor = '';
        campoOtro.placeholder = "Especificar...";
    }
    
    // Ocultar mensaje de error
    const errorSpan = preguntaElement.querySelector('.error-message');
    if (errorSpan) {
        errorSpan.style.display = 'none';
    }
}

function PreguntaAnterior() {
    guardarEnLocalStorage(); 
    document.getElementById(contador).hidden = true;
    contador--;
    document.getElementById(contador).hidden = false;
    
    if(contador === 1){
       document.getElementById("Anterior").hidden = true;
       document.getElementById("Menu").hidden = false;
    }
    
    var totalfinal = totalSecciones - 1;
    if(bandera === 1 && contador === totalfinal){   
        document.getElementById("Siguiente").hidden = false;
    }
    
    // Actualizar visibilidad del botón de enviar
    actualizarBotonEnviar();
    
    window.scrollTo(0, 0);
}

// Función para actualizar los botones de navegación
function actualizarBotonesNavegacion() {
    var total = document.getElementById("total_seccion").textContent;
    var totalEntero = parseInt(total);
    
    if (contador > 1) {
        document.getElementById("Anterior").hidden = false;
        document.getElementById("Menu").hidden = true;
    } else {
        document.getElementById("Anterior").hidden = true;
        document.getElementById("Menu").hidden = false;
    }
    
    if (contador === totalEntero) {
        document.getElementById("Siguiente").hidden = true;
        bandera = 1;
    } else {
        document.getElementById("Siguiente").hidden = false;
    }
}

// Función para calcular la edad a partir de una fecha de nacimiento
    function calcularEdad(fechaNacimiento) {
        const hoy = new Date();
        const nacimiento = new Date(fechaNacimiento);

        if (isNaN(nacimiento.getTime())) return ""; // Fecha inválida

        // Validar que la fecha no sea futura
        if (nacimiento > hoy) {
            alert("La fecha de nacimiento no puede ser en el futuro");
            return "";
        }

        let edad = hoy.getFullYear() - nacimiento.getFullYear();
        const mes = hoy.getMonth() - nacimiento.getMonth();

        if (mes < 0 || (mes === 0 && hoy.getDate() < nacimiento.getDate())) {
            edad--;
        }
        
        if (edad<18){
            alert("La edad es menor a 18");
            return "";
        }

        return edad >= 0 ? edad.toString() : "";
    }

    // Función mejorada para manejar campos relacionados
    function manejarCamposRelacionados(preguntaId, valor) {
        const relacion = preguntasRelacionadas[preguntaId];
        if (!relacion) return;

        // Buscar el campo dependiente de varias formas
        let inputDependiente = document.getElementById(`P_${relacion.preguntaDependiente}`);

        if (!inputDependiente) {
            // Intentar encontrar por data-pregunta-id
            const preguntaElement = document.querySelector(`[data-pregunta-id="${relacion.preguntaDependiente}"]`);
            if (preguntaElement) {
                inputDependiente = preguntaElement.querySelector('input[type="number"]');
            }
        }

        if (!inputDependiente) {
            console.error(`No se pudo encontrar el campo dependiente para pregunta ${relacion.preguntaDependiente}`);
            return;
        }

        if (relacion.tipoCalculo === "edad") {
            const edad = calcularEdad(valor);

            // Si la fecha es inválida, limpiar el campo de fecha
            if (edad === "" && valor) {
                const campoFecha = document.getElementById(`P_${preguntaId}`);
                if (campoFecha) campoFecha.value = "";
            }

            // Asignar valores y estilos
            inputDependiente.value = edad;
            inputDependiente.readOnly = true;
            inputDependiente.style.backgroundColor = "#f0f0f0";
            inputDependiente.style.color = "#666";
            inputDependiente.style.cursor = "not-allowed";
            
            // Llamar al callback si existe
            if (relacion.onCambio) {
                relacion.onCambio(edad); // Pasar la edad calculada
            }
        }
    }

    
    // Agrega la función faltante de validación de fecha
    function validarFechaNacimiento(fechaNacimiento) {
        const hoy = new Date();
        const nacimiento = new Date(fechaNacimiento);
        return nacimiento <= hoy;
    }
    // Función para aplicar máscara de teléfono
    function configurarMascaraTelefono() {
        const campoTelefono = document.getElementById('P_9');
        if (!campoTelefono) {
            console.error('No se encontró el campo de teléfono con ID P_9');
            return;
        }
        // Crear elemento para mensaje de error
        const errorSpan = document.createElement('span');
        errorSpan.className = 'error-message';
        errorSpan.style.display = 'none';
        errorSpan.style.color = '#ff4444';
        errorSpan.style.fontSize = '0.8em';
        errorSpan.style.marginTop = '5px';
        errorSpan.style.display = 'block';
        campoTelefono.parentNode.appendChild(errorSpan);

        campoTelefono.placeholder = "Ej. 449-123-4567";
        campoTelefono.maxLength = 12;

        campoTelefono.addEventListener('input', function(e) {
            // Mantener la posición del cursor
            const cursorPos = this.selectionStart;
            const prevLength = this.value.length;

            // Solo números
            let valor = this.value.replace(/\D/g, '');

            // Aplicar formato
            let formatted = '';
            if (valor.length > 0) {
                formatted = valor.substring(0, 3);
            }
            if (valor.length > 3) {
                formatted += '-' + valor.substring(3, 6);
            }
            if (valor.length > 6) {
                formatted += '-' + valor.substring(6, 10);
            }

            this.value = formatted;

            // Ocultar mensaje de error mientras escribe
            errorSpan.style.display = 'none';
            this.style.borderColor = '';
        });

        campoTelefono.addEventListener('blur', function() {
            const digits = this.value.replace(/\D/g, '');
            if (digits && digits.length < 10) {
                errorSpan.textContent ='El teléfono debe tener 10 dígitos';
                errorSpan.style.display = 'block';
                this.style.borderColor = '#ff4444';
                this.focus();
            } else {
                errorSpan.style.display = 'none';
                this.style.borderColor = '';
            }
        });

        console.log('Máscara de teléfono configurada para P_9'); // Para depuración
    }
    
    function configurarValidacionEmail() {
        const campoEmail = document.getElementById('P_10');
        if (!campoEmail) {
            console.error('No se encontró el campo de email con ID P_10');
            return;
        }

        // Crear elemento para mensaje de error
        const errorSpan = document.createElement('span');
        errorSpan.className = 'error-message';
        errorSpan.style.display = 'none';
        errorSpan.style.color = '#ff4444';
        errorSpan.style.fontSize = '0.8em';
        errorSpan.style.marginTop = '5px';
        errorSpan.style.display = 'block';
        campoEmail.parentNode.appendChild(errorSpan);

        campoEmail.placeholder = "Ej. usuario@dominio.com";
        campoEmail.type = "email";

        // Expresión regular para validar email
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

        campoEmail.addEventListener('input', function() {
            if (this.value) {
                if (emailRegex.test(this.value)) {
                    this.style.borderColor = '#4CAF50'; // Verde cuando es válido
                    errorSpan.style.display = 'none';
                } else {
                    this.style.borderColor = '#ff9800'; // Naranja mientras escribe
                    errorSpan.style.display = 'none';
                }
            } else {
                this.style.borderColor = '';
                errorSpan.style.display = 'none';
            }
        });

        campoEmail.addEventListener('blur', function() {
            if (this.value && !emailRegex.test(this.value)) {
                errorSpan.textContent = 'Ingrese un correo válido (ej: nombre@dominio.com)';
                errorSpan.style.display = 'block';
                this.style.borderColor = '#ff4444';
                this.focus();
            } else {
                errorSpan.style.display = 'none';
                this.style.borderColor = this.value ? '#4CAF50' : '';
            }
        });
    }
    function bloquearRadios(nameAttribute, applyContainerStyle = true) {
        const radios = document.querySelectorAll(`input[name="${nameAttribute}"]`);

        if (radios.length > 0) {
            radios.forEach(radio => {
                // 1. Quitar disabled y usar readonly (aunque no existe para radios)
                radio.disabled = false;
                radio.readOnly = true; // No tiene efecto en radios, pero lo dejamos por claridad

                // 2. Bloquear interacción con eventos y CSS
                radio.style.pointerEvents = "none"; // Deshabilita clics
                radio.style.opacity = "0.7"; // Efecto visual de deshabilitado

                // 3. Estilo para el label asociado
                const label = document.querySelector(`label[for="${radio.id}"]`);
                if (label) {
                    Object.assign(label.style, {
                        color: "#666",
                        cursor: "not-allowed",
                        opacity: "0.9"
                    });
                }

                // 4. Prevenir cambios mediante eventos
                radio.addEventListener('click', (e) => {
                    e.preventDefault();
                    e.stopPropagation();
                });
            });

            // Estilo para el contenedor (opcional, igual que antes)
            if (applyContainerStyle) {
                const container = radios[0].closest('[data-pregunta-id]');
                if (container) {
                    Object.assign(container.style, {
                        backgroundColor: "#f5f5f5",
                        padding: "10px",
                        borderRadius: "4px",
                        borderLeft: "3px solid #ddd"
                    });
                }
            }
        }
    }
    
    const radiosABloquear = [
    'P_89',
    'P_92',
    'P_93'
    ];
    // Función para guardar todas las respuestas en localStorage
    function guardarEnLocalStorage() {
    const formData = {};
    const allInputs = document.querySelectorAll('input, select, textarea');

    allInputs.forEach(input => {
        const name = input.name || input.id;
        
        if (input.type === 'checkbox') {
            if (!formData[name]) formData[name] = [];
            if (input.checked) {
                formData[name].push(input.value);
            }
        } else if (input.type === 'radio') {
            if (input.checked) {
                formData[name] = input.value;
            }
        } else {
            formData[name] = input.value;
        }
    });

    formData['seccionActual'] = contador;
    localStorage.setItem('cuestionarioData', JSON.stringify(formData));
    
    // Feedback visual opcional
    mostrarFeedbackGuardado();
}

// Función para mostrar feedback de guardado (opcional)
function mostrarFeedbackGuardado() {
    // Crear o mostrar un mensaje de "Guardado"
    let feedback = document.getElementById('feedbackGuardado');
    
    if (!feedback) {
        feedback = document.createElement('div');
        feedback.id = 'feedbackGuardado';
        feedback.style.cssText = `
            position: fixed;
            bottom: 20px;
            right: 20px;
            background: #4CAF50;
            color: white;
            padding: 10px 15px;
            border-radius: 4px;
            font-size: 14px;
            z-index: 10000;
            opacity: 0;
            transition: opacity 0.3s;
        `;
        document.body.appendChild(feedback);
    }
    
    feedback.textContent = '✓ Guardado';
    feedback.style.opacity = '1';
    
    // Ocultar después de 2 segundos
    setTimeout(() => {
        feedback.style.opacity = '0';
    }, 2000);
}

    // Función para cargar datos desde localStorage
    function cargarDesdeLocalStorage() {
        const savedData = localStorage.getItem('cuestionarioData');
        if (!savedData) return false;

        try {
            const formData = JSON.parse(savedData);

            // Restaurar la sección actual si existe
            if (formData.seccionActual) {
                contador = formData.seccionActual;
                // Ocultar todas las secciones y mostrar la actual
                for (let i = 1; i <= totalSecciones; i++) {
                    const seccion = document.getElementById(i.toString());
                    if (seccion) {
                        seccion.hidden = (i !== contador);
                    }
                }
                actualizarBotonesNavegacion();
                actualizarBotonEnviar();
            }

            // Restaurar valores de los campos
            Object.keys(formData).forEach(key => {
                if (key === 'seccionActual') return;

                const value = formData[key];

                if (Array.isArray(value)) {
                    value.forEach(val => {
                        const checkbox = document.querySelector(`input[name="${key}"][value="${val}"]`);
                        if (checkbox) checkbox.checked = true;
                    });
                } else {
                    const input = document.querySelector(`[name="${key}"]`) || document.getElementById(key);
                    if (input) {
                        if (input.type === 'checkbox' || input.type === 'radio') {
                            const option = document.querySelector(`[name="${key}"][value="${value}"]`);
                            if (option) option.checked = true;
                        } else {
                            input.value = value;
                        }
                    }
                }
            });

            // RECALCULAR CONDICIONALES POR EDAD - ESTO ES LO QUE FALTABA
            setTimeout(() => {
                calcularIMC();
                calcularPromedioPresion();
                clasificarPresionArterial();
                clasificarIMC();
                generarFolioAutomatico();

                // EJECUTAR CONDICIONALES POR EDAD DESPUÉS DE CARGAR LOS DATOS
                aplicarCondicionalesPorEdadAlCargar();

                // Reaplicar lógica de saltos condicionales
                document.querySelectorAll('input:checked, select').forEach(element => {
                    manejarCambioRespuesta(element);
                });
            }, 100);

            console.log('Datos cargados desde localStorage');
            return true;
        } catch (error) {
            console.error('Error al cargar datos desde localStorage:', error);
            return false;
        }
    }

    // NUEVA FUNCIÓN: Aplicar condicionales por edad al cargar los datos
    function aplicarCondicionalesPorEdadAlCargar() {
        const edad = parseInt(obtenerValorRespuesta(3)) || 0;
        const sexo = obtenerValorRespuesta(4);

        console.log('Aplicando condicionales por edad:', {edad, sexo});

        // Aplicar todas las reglas condicionales basadas en edad
        manejarCondicionalesPorEdad();

        // Forzar la ejecución de cambios en el género (que también depende de la edad)
        const preguntaGenero = document.querySelector('input[name="P_4"]:checked');
        if (preguntaGenero) {
            manejarCambioRespuesta(preguntaGenero);
        }

        // Aplicar reglas específicas de saltos condicionales que dependen de edad
        aplicarSaltosDependientesDeEdad();
    }

    // FUNCIÓN AUXILIAR: Aplicar saltos condicionales que dependen de la edad
    function aplicarSaltosDependientesDeEdad() {
        const edad = parseInt(obtenerValorRespuesta(3)) || 0;

        // Revisar todos los saltos condicionales y aplicar los que dependan de edad
        Object.keys(saltosCondicionales).forEach(preguntaId => {
            const reglas = saltosCondicionales[preguntaId];

            // Si las reglas tienen manejo personalizado que depende de edad, ejecutarlas
            if (reglas.manejarCambioPersonalizado) {
                const elemento = document.querySelector(`input[name="P_${preguntaId}"]:checked`);
                if (elemento) {
                    const valor = obtenerTextoRespuesta(elemento);
                    reglas.manejarCambioPersonalizado(valor);
                }
            }
        });
    }

    // Función para limpiar localStorage
    function limpiarLocalStorage() {
        localStorage.removeItem('cuestionarioData');
        console.log('Datos eliminados de localStorage');
    }
    // Función para guardado automático con debounce (evita guardar demasiadas veces)
    function configurarGuardadoAutomatico() {
        let timeoutId;

        document.querySelectorAll('input, select, textarea').forEach(campo => {
            // Para campos de texto, usar input event con debounce
            if (campo.type === 'text' || campo.type === 'number' || campo.tagName === 'TEXTAREA') {
                campo.addEventListener('input', function() {
                    clearTimeout(timeoutId);
                    timeoutId = setTimeout(guardarEnLocalStorage, 1000); // Guarda después de 1 segundo de inactividad
                });
            }

            // Para radios, checkboxes y selects, guardar inmediatamente al cambiar
            if (campo.type === 'radio' || campo.type === 'checkbox' || campo.tagName === 'SELECT') {
                campo.addEventListener('change', function() {
                    guardarEnLocalStorage();
                });
            }
        });

        // También guardar cuando el usuario pierde el foco de un campo
        document.querySelectorAll('input, textarea').forEach(campo => {
            campo.addEventListener('blur', function() {
                guardarEnLocalStorage();
            });
        });
    }
// Event listener mejorado
document.addEventListener('DOMContentLoaded', function() {
    // 1. Configuración inicial
    document.getElementById('1').hidden = false;
    actualizarBotonesNavegacion();
    actualizarBotonEnviar();

    // 2. Configurar campos readonly
    const camposReadonly = [
        { id: 'P_3', type: 'number' },  // Edad
        { id: 'P_8', type: 'text' },    // Folio
        { id: 'P_83', type: 'text' },   // IMC
        { id: 'P_193_sist', type: 'text' },
        { id: 'P_193_diast', type: 'text' },
        { id: 'P_194', type: 'text' }
    ];

    camposReadonly.forEach(campo => {
        const input = document.getElementById(campo.id);
        if (input) {
            input.readOnly = true;
            Object.assign(input.style, {
                backgroundColor: "#f0f0f0",
                color: "#666",
                cursor: "not-allowed"
            });
            if (campo.type === 'number' && !input.value) {
                input.value = "";
            }
        }
    });
    
    // Bloquear todos los radios especificados
    radiosABloquear.forEach(name => bloquearRadios(name));
   
    //Configurar Mascara Numero Telefonico:
    configurarMascaraTelefono();
    configurarValidacionEmail();

    configurarMascarasDecimales();
    configurarMascarasEnteros();
    configurarGuardadoAutomatico();
    // Intentar cargar datos guardados
    setTimeout(() => {
    const datosCargados = cargarDesdeLocalStorage();
        if (datosCargados) {
            if (confirm('Se encontraron respuestas guardadas. ¿Deseas continuar donde quedaste?')) {
                // Los datos ya se cargaron, ahora aplicar condicionales
                setTimeout(aplicarCondicionalesPorEdadAlCargar, 200);
            } else {
                limpiarLocalStorage();
                location.reload();
            }
        }
    }, 500);
    
    // Calcular IMC inicial si existen peso y talla
    if (document.getElementById('P_81') && document.getElementById('P_82')) {
        setTimeout(calcularIMC, 100);
    }

    const preguntaGenero = document.querySelector('input[name="P_4"]');
    if (preguntaGenero) {
        preguntaGenero.addEventListener('change', function() {
            manejarCambioRespuesta(this);
        });
        
        // Ejecutar una vez al cargar para establecer el estado inicial
        if (preguntaGenero.checked) {
            manejarCambioRespuesta(preguntaGenero);
        }
    }
    
    // 4. Configurar campos de presión arterial
    const camposPresion = [
        'P_84_sist', 'P_84_diast', 
        'P_192_sist', 'P_192_diast',
        'P_193_sist', 'P_193_diast'
    ];
    
    camposPresion.forEach(id => {
        const campo = document.getElementById(id);
        if (campo) {
            // Validar que solo contenga números
            campo.addEventListener('input', function() {
                this.value = this.value.replace(/[^0-9]/g, '');
            });
            
            // Configurar eventos según el tipo de campo
             // Configurar solo para P_85 y P_86 (P_87 se llena programáticamente)
            ['P_84_sist', 'P_84_diast', 'P_192_sist', 'P_192_diast'].forEach(id => {
                const campo = document.getElementById(id);
                if (campo) {
                    campo.addEventListener('input', function() {
                        this.value = this.value.replace(/[^0-9]/g, ''); // Solo números
                    });
                    campo.addEventListener('change', calcularPromedioPresion);
                }
            });
        }
    });

    // 5. Eventos generales para todos los inputs
    document.querySelectorAll('input, select, textarea').forEach(input => {
        // Manejar cambios normales
        input.addEventListener('change', function() {
            const scrollPosition = window.scrollY;
            manejarCambioRespuesta(this);
            
            // Manejo especial para preguntas 178-181
            const preguntaElement = this.closest('[data-pregunta-id]');
            if (preguntaElement) {
                const preguntaId = parseInt(preguntaElement.getAttribute('data-pregunta-id'));
                if ([174, 175, 176, 177].includes(preguntaId)) {
                    const reglas181 = saltosCondicionales[177];
                    if (reglas181) {
                        const debeOcultar = reglas181.condicionAdicional();
                        reglas181.preguntasAOcultar.forEach(p => {
                            debeOcultar ? ocultarPregunta(p, reglas181.valorPorDefecto) : mostrarPregunta(p);
                        });
                    }
                }
            }
            window.scrollTo(0, scrollPosition);
        });
        
        // Folio automático para nombre (P_1)
        if (input.id === 'P_1' && input.type === 'text') {
            input.addEventListener('input', generarFolioAutomatico);
        }
        
        // Prevenir envío con Enter
        if (input.type === 'text' || input.type === 'number') {
            input.addEventListener('keydown', function(e) {
                if (e.key === 'Enter') {
                    e.preventDefault();
                    // Mover al siguiente campo
                    const form = this.closest('form');
                    const focusable = Array.from(form.querySelectorAll('input, select, textarea'))
                        .filter(el => !el.disabled && !el.readOnly);
                    const index = focusable.indexOf(this);
                    if (index > -1 && index < focusable.length - 1) {
                        focusable[index + 1].focus();
                    }
                }
            });
        }
    });
    document.querySelectorAll('input, select, textarea').forEach(input => {
        if (!input.readOnly) {
            input.addEventListener('change', function() {
                const preguntaElement = this.closest('[data-pregunta-id]');
                if (preguntaElement) {
                    const esValida = validarPregunta(preguntaElement);
                    if (esValida) {
                        limpiarError(preguntaElement);
                    } else {
                        resaltarError(preguntaElement);
                    }
                }
            });
        }
    });
    // Eliminar antes de enviar el formulario
    document.querySelector('form').addEventListener('submit', function(e) {
        console.log('Limpiando datos por terminar encuesta');
        limpiarLocalStorage();
    });
});