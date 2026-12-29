package com.example.game.data

import com.example.game.model.LoreChapter
import com.example.game.model.LoreLog

/**
 * Historia de fondo completa de NecroRig: USG Helios-9 y el Marcador Carmesí Ω-07.
 */
object LoreCatalog {

  const val PROLOGUE_TITLE = "EL SILENCIO DEL HELIOS-9"
  const val PROLOGUE_BODY =
    "Año 2541. El carguero minero planetario USG Helios-9 partió hacia el cinturón fracturado de Aegis-IV " +
      "para extraer núcleos de isótopos pesados. Tres semanas después, una señal armónica imposible emergió " +
      "desde el interior de la corteza: un obelisco negro tallado con glifos carmesí bautizado como " +
      "el Marcador Ω-07.\n\n" +
      "Al subirlo a bordo, los sistemas de soporte vital comenzaron a resonar en la misma frecuencia. " +
      "La tripulación sufrió alucinaciones auditivas, luego psicosis colectiva y finalmente la Convergencia: " +
      "una mutación biomecánica que reconstruye cadáveres y chatarra en aberraciones devotas del obelisco.\n\n" +
      "Eres Mateo Kael, Ingeniero de Turno Cero. Tu traje RIG es lo único que aún resiste la señal. " +
      "Con tus armas mineras recalibradas según antiguos tratados de armería y combate visceral, " +
      "deberás atravesar los 20 niveles del navío, purgar a los 30 mini-jefes guardianes y destruir " +
      "a los 24 jefes nacidos del Marcador antes de que el Helios-9 alcance la Tierra."

  val chapters: List<LoreChapter> = listOf(
    LoreChapter(
      actIndex = 0,
      title = "ACTO I · LA CUARENTENA",
      levelsRange = "NIVELES 1–4",
      summary =
        "El ala médica cayó en 14 minutos. Los primeros infectados aún conservaban las placas del uniforme " +
          "cuando sus huesos se abrieron en guadañas. Los médicos sellaron las esclusas, pero el Marcador aprendió a abrirlas.",
    ),
    LoreChapter(
      actIndex = 1,
      title = "ACTO II · EL CORAZÓN DE HIERRO",
      levelsRange = "NIVELES 5–8",
      summary =
        "En Ingeniería y Fundición la biomasa se fusionó con turbinas, pistones y reactores de plasma. " +
          "Las máquinas no detienen la plaga: la alimentan con calor y titanio fundido.",
    ),
    LoreChapter(
      actIndex = 2,
      title = "ACTO III · JARDÍN DE ESPORAS",
      levelsRange = "NIVELES 9–12",
      summary =
        "La sección de Hidropónicos y Criogenia debía conservar oxígeno para la colonia. " +
          "Ahora exhala niebla tóxica verde y alberga criaturas nacidas del hielo contaminado.",
    ),
    LoreChapter(
      actIndex = 3,
      title = "ACTO IV · ECO DEL PUENTE",
      levelsRange = "NIVELES 13–16",
      summary =
        "En las cubiertas de mando y comunicaciones, el capitán y sus oficiales siguen transmitiendo " +
          "la señal hacia la órbita terrestre. Cada antena destruida debilita el coro carmesí.",
    ),
    LoreChapter(
      actIndex = 4,
      title = "ACTO V · LA CONVERGENCIA",
      levelsRange = "NIVELES 17–20",
      summary =
        "Bajo la quilla rota del Helios-9 late el Foso del Marcador. Aquí no reina la soledad: " +
          "parejas de jefes gemelos custodian los sellos finales hasta el Leviatán y la Voluntad de Ω-07.",
    ),
  )

  val logs: List<LoreLog> = listOf(
    LoreLog(
      id = "log_01",
      code = "BITÁCORA 01",
      title = "No mires las grietas rojas",
      author = "Ing. Valeria Cruz · Nivel 1",
      unlockLevel = 1,
      body =
        "Si alguien encuentra esto en el Banco de Mantenimiento: los glifos del obelisco no están tallados, " +
          "se reescriben solos cuando parpadean las luces de emergencia. Si escuchas un zumbido dulce dentro del casco, " +
          "descarga un pulso de Estasis junto al pecho y corta antes de que te abracen.",
    ),
    LoreLog(
      id = "log_02",
      code = "BITÁCORA 02",
      title = "Protocolo de Armería Antigua",
      author = "Armero D. Solís · Nivel 4",
      unlockLevel = 4,
      body =
        "Las pistolas convencionales no frenan el impulso nervioso de un necrómorfo. Modifiqué las cortadoras " +
          "y sierras con bisagras de doble modo: forma rápida para abrir guardia y forma extendida para partir " +
          "blindaje. Un disparo de estasis justo antes del zarpazo abre su núcleo al golpe visceral.",
    ),
    LoreLog(
      id = "log_03",
      code = "BITÁCORA 03",
      title = "La carne también recuerda",
      author = "Dr. K. Morales · Nivel 7",
      unlockLevel = 7,
      body =
        "Tomé muestras del Bruto del Reactor. Sus ecos de biomasa contienen fragmentos de memoria humana: " +
          "nombres, turnos, promesas. Por eso se acumulan alrededor de los Marcadores de Sangre cuando muere un " +
          "portador del traje RIG. Recupera tus ecos rápido o se unirán al coro.",
    ),
    LoreLog(
      id = "log_04",
      code = "BITÁCORA 04",
      title = "Fallo en las Cámaras Criogénicas",
      author = "Téc. M. Herrera · Nivel 11",
      unlockLevel = 11,
      body =
        "Bajamos la temperatura a -180 °C esperando congelar la infección. Solo conseguimos endurecer " +
          "su caparazón como cristal volcánico. Si no llevas armas escaladas en Ingeniería o Lanza Térmica, " +
          "te partirán en dos antes de que recargue el gel médico.",
    ),
    LoreLog(
      id = "log_05",
      code = "BITÁCORA 05",
      title = "La Orden del Puente",
      author = "Cap. A. Navarro · Nivel 15",
      unlockLevel = 15,
      body =
        "Encendí la baliza de largo alcance. Que no nos rescaten… que nos estudien. La humanidad cree que " +
          "está hecha para construir naves, pero el Marcador nos está ensamblando en algo más grande. " +
          "Puse dos guardias gemelos en cada cámara final. Si llegas allí, Kael, acaba con todos.",
    ),
    LoreLog(
      id = "log_06",
      code = "BITÁCORA 06",
      title = "Último Mensaje del RIG",
      author = "Mateo Kael · Nivel 20",
      unlockLevel = 20,
      body =
        "Mi columna RIG parpadea en rojo y el aire sabe a cobre caliente. Frente a mí no hay solo carne: " +
          "es la voz misma de Ω-07 encarnada en dos entidades supremas. Una última recarga de plasma, " +
          "una última voltereta perfecta. Que el silencio vuelva al Helios-9.",
    ),
  )
}
