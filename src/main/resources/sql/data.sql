USE cinemex;

INSERT INTO generos (id, nombre) VALUES
    (1, 'Accion'), (2, 'Aventura'), (3, 'Comedia'), (4, 'Drama'),
    (5, 'Ciencia ficcion'), (6, 'Terror'), (7, 'Animacion'), (8, 'Suspenso');

-- Usuario administrador: correo admin@cinemex.mx, contrasena admin123.
-- El hash usa PBKDF2-HMAC-SHA256 (120000 iteraciones) igual que util/HashUtil.java.
INSERT INTO usuarios (nombre, correo, password_hash, rol) VALUES
    ('Administrador', 'admin@cinemex.mx', 'Y2luZW1leHNhbHQxMjM0NQ==:wM34i91OSyTpTswxLbftP9JUHWgOUx0H2RSjWn/3530=', 'ADMINISTRADOR'),
    ('Cliente Prueba', 'cliente@cinemex.mx', 'Y2luZW1leHNhbHQxMjM0NQ==:wM34i91OSyTpTswxLbftP9JUHWgOUx0H2RSjWn/3530=', 'CLIENTE');

-- Peliculas de prueba. api_id unico: el administrador importa las reales desde la API.
INSERT INTO peliculas (api_id, titulo, sinopsis, duracion, genero, director, clasificacion, estatus, poster_path) VALUES
    (990001, 'El origen', 'Un ladron que roba secretos mediante la tecnologia compartida de los suenos.', 148, 'Ciencia ficcion', 'Christopher Nolan', 'B15', 'EN_CARTELERA', NULL),
    (990002, 'La prueba de fuego', 'Un joven piloto se entrena para proteger a su mundo.', 143, 'Aventura', 'Denis Villeneuve', 'B', 'EN_CARTELERA', NULL),
    (990003, 'El gran estreno', 'Una compañia de teatro se prepara para su funcion mas importante.', 105, 'Comedia', 'Woody Allen', 'A', 'PROXIMAMENTE', NULL);

INSERT INTO cines (id, nombre, direccion, ciudad) VALUES
    (1, 'Cinemex Santa Fe', 'Vasco de Quiroga 3800, Santa Fe', 'CDMX'),
    (2, 'Cinemex Reforma', 'Paseo de la Reforma 222, Juarez', 'CDMX');

INSERT INTO salas (id, cine_id, numero, tipo, filas, columnas) VALUES
    (1, 1, 1, 'TRADICIONAL', 6, 10),
    (2, 1, 2, 'VIP', 5, 8),
    (3, 2, 1, 'PLATINO', 5, 10),
    (4, 2, 2, 'MACRO_XE', 8, 14);

-- MySQL no acepta WITH RECURSIVE antes de INSERT, por eso se usan tablas derivadas.
INSERT INTO asientos (sala_id, fila, numero)
SELECT s.id, f.fila, c.numero
FROM salas s
JOIN (
    SELECT 1 AS n, 'A' AS fila UNION ALL SELECT 2, 'B' UNION ALL SELECT 3, 'C'
    UNION ALL SELECT 4, 'D' UNION ALL SELECT 5, 'E' UNION ALL SELECT 6, 'F'
    UNION ALL SELECT 7, 'G' UNION ALL SELECT 8, 'H'
) f ON f.n <= s.filas
JOIN (
    SELECT 1 AS numero UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
    UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8
    UNION ALL SELECT 9 UNION ALL SELECT 10 UNION ALL SELECT 11 UNION ALL SELECT 12
    UNION ALL SELECT 13 UNION ALL SELECT 14
) c ON c.numero <= s.columnas;

-- Peliculas actuales de la API (now_playing, es-MX, region MX).
INSERT IGNORE INTO peliculas (api_id, titulo, sinopsis, duracion, genero, director, clasificacion, estatus, poster_path) VALUES
    (1300968, 'Los Juegos del Hambre: Amanecer en la cosecha', 'Ambientada décadas antes de los eventos liderados por Katniss y Peeta, la historia sigue a Haymitch Abernathy, el enigmático ganador del 50° Torneo de Los juegos del hambre, en una versión más brutal y decisiva de la competencia. La película también mostrará la primera aparición televisiva de Caesar Flickerman, cuya cobertura transformará para siempre la forma en que Panem vive los Juegos.', 90, 'Ciencia ficción', 'N/D', 'B', 'EN_CARTELERA', '/A6sGXTUUnrzs6ZLil0K6wafH25L.jpg'),
    (656908, 'Ramayana: El Nacimiento de una Leyenda', 'Una antigua epopeya sigue a un joven príncipe y a una princesa, cuyo matrimonio y posterior exilio marcan el comienzo de un viaje legendario. Su historia de amor, deber y destino prepara el terreno para desafíos aún mayores.', 90, 'Fantasía', 'N/D', 'B', 'EN_CARTELERA', '/nzL1ySE6vdmR6RxXhE7gLggkp41.jpg'),
    (1381071, 'Godzilla Minus Zero', 'La guerra dejó a Japón en la ruina, y Godzilla lo sumió en una situación aún peor. Han pasado dos años desde entonces, y el país ha librado una lucha ardua por recuperarse y finalmente retomar su vida cotidiana. Justo cuando la humanidad lograba aferrarse a una paz duramente conquistada, una nueva amenaza irrumpe, aplastando la esperanza en un instante.', 90, 'Ciencia ficción', 'N/D', 'B', 'EN_CARTELERA', '/8VKjocpP0EiUiUzTPWwz7TV2kWP.jpg'),
    (1567605, 'Ebenezer: Los fantasmas de Navidad', 'Una emocionante historia de fantasmas ambientada en el Londres de Dickens, que sigue el viaje sobrenatural de un hombre para enfrentar su pasado, presente y futuro mientras lucha por una segunda oportunidad de redención.', 90, 'Fantasía', 'N/D', 'B', 'EN_CARTELERA', '/ekfB30eDEJAHHEW7yI4gLcq0k3A.jpg'),
    (791523, 'Wildwood: El bosque salvaje', 'Después de que su hermano bebé es secuestrado por una parvada de cuervos, la decidida adolescente Prue McKeel y su compañero Curtis Mehlberg inician una desesperada misión de rescate hacia el Bosque Impasable, un bosque encantado oculto justo más allá de Portland, Oregón.', 90, 'Animación', 'N/D', 'B', 'EN_CARTELERA', '/3AxfnEViGaVspgifEag5au5bVJc.jpg'),
    (1153576, 'Street Fighter', 'En 1993, los distanciados luchadores Ryu y Ken Masters se ven obligados a volver a la acción cuando la misteriosa Chun-Li los recluta para el próximo Torneo Mundial de Guerreros.', 90, 'Acción', 'N/D', 'B', 'EN_CARTELERA', '/j9Ukn1hRqSyv5qhHgDHd1s1Dhsg.jpg'),
    (1286656, 'Yo Soy Rocky', 'Un actor desconocido, sin dinero ni contactos, tenía una sola convicción: no solo escribiría Rocky, sino que él sería Rocky Balboa. Rechazado una y otra vez por los estudios, Sylvester Stallone lo apostó todo por sí mismo y se negó a ceder el papel, incluso cuando le ofrecieron una fortuna por hacerlo.', 90, 'Drama', 'N/D', 'B', 'EN_CARTELERA', '/6ItqVHcsb2swkE7ajS6EVCH2mpd.jpg'),
    (1400940, 'Clayface', 'Para mantener su relevancia como actor de películas clase B, Matt Hagen se inyecta una sustancia solo para descubrir que puede remodelar su rostro y su forma.', 90, 'Terror', 'N/D', 'B', 'EN_CARTELERA', '/avCm6vJzdIz9SCIZJ2CuBupGWDQ.jpg'),
    (1437511, 'Cómo robar un banco', 'Una banda de ladrones expertos en redes sociales transmite en vivo sus audaces robos bancarios, sin darse cuenta de que la fama viral que están ganando los ha puesto en la mira de un veterano agente del FBI y una brillante ingeniera de software. A pesar de que este dúo fuera de lo común los sigue cada vez más de cerca, la organización criminal lleva sus límites al extremo, arriesgándolo todo por sus ideales y por el golpe más ambicioso de sus vidas hasta ahora.', 90, 'Acción', 'N/D', 'B', 'EN_CARTELERA', '/iHqjtNxzLmfWei4poUdckHmsBBz.jpg'),
    (1117898, 'El gato con sombrero', 'Un astuto gato lleva el caos con sus travesuras a la vida de un par de hermanos que lidian con su mudanza a una nueva ciudad.', 90, 'Animación', 'N/D', 'B', 'EN_CARTELERA', '/5rS3PbnARmbbL3LiLhEX3Tr0l6k.jpg'),
    (891621, 'Caballo salvaje nueve', 'Poco antes del golpe de estado chileno de 1973, los agentes de la CIA Chris y Lee son enviados desde Santiago a la Isla de Pascua por su jefa de la oficina, MJ. Entre las emblemáticas estatuas de la isla, y mientras los veteranos compañeros lidian con sus oscuros pasados y conspiraciones actuales, el nuevo vínculo que Chris establece con un par de estudiantes rebeldes amenaza con desbaratar el viaje de todos a este remoto paraíso.', 90, 'Comedia', 'N/D', 'B', 'EN_CARTELERA', '/ulvGcZer26aBaNG0s4IEJGyyLIq.jpg'),
    (1281331, 'El poder de la red', 'Explora las prácticas internas de Facebook, la difusión de información falsa, el impacto en la salud mental de los adolescentes y la conexión con los eventos del 6 de enero en el Capitolio.', 90, 'Drama', 'N/D', 'B', 'EN_CARTELERA', '/ls1KWflioSJgCcKhDr6ykvYmgbI.jpg'),
    (1377237, 'Entrega al límite', 'Hank es un mensajero encargado de transportar un órgano que puede salvarle la vida a un joven receptor. Pero la misión se vuelve una carrera contra el tiempo cuando un despiadado jefe del crimen hará lo que sea necesario para quedarse con él.', 90, 'Acción', 'N/D', 'B', 'EN_CARTELERA', '/gxrGVQdFmc3xxVn6UyY31ZjqM0s.jpg'),
    (1366, 'Rocky', 'Cuando el campeón mundial de boxeo de peso pesado, Apollo Creed quiere darle a un luchador desconocido una oportunidad por el título como un truco publicitario, sus manejadores eligen a Rocky Balboa, un coleccionista sin educación para un prestamista de Filadelfia. Rocky se une con el entrenador Mickey Goldmill para aprovechar al máximo esta vez en un descanso de por vida.', 90, 'Drama', 'N/D', 'B', 'EN_CARTELERA', '/pPUCBcsRyuMSoYLm1lUdpMEOknS.jpg'),
    (1255833, 'La caída de la ballena', 'Tras la muerte de su padre, Jay Gardiner se sumerge en la costa central de California en busca de sus restos, hasta que es tragado por una enorme ballena.', 90, 'Suspense', 'N/D', 'B', 'EN_CARTELERA', '/5d8BZCZQaO3gCdP9JaA5B5qGFsH.jpg'),
    (1503762, 'Sensatez y sentimiento', 'Una nueva visión de la icónica novela de Jane Austen con una historia encantadora, ingeniosa y profundamente conmovedora sobre el amor y la hermandad.', 90, 'Drama', 'N/D', 'B', 'EN_CARTELERA', '/xmfC7mUIZWyc0Mez55qwoHTQUNJ.jpg'),
    (1623376, 'ブルーロック', NULL, 90, 'Acción', 'N/D', 'B', 'EN_CARTELERA', '/is62bAmW4fHrJtbn0sjxWRb6psq.jpg'),
    (1284046, 'Aniquilación', 'Cuando un escuadrón rebelde de supersoldados modificados genéticamente se desata en el desierto, una francotiradora del ejército debe desatar el infierno para proteger a su hija pequeña.', 90, 'Acción', 'N/D', 'B', 'EN_CARTELERA', '/tRVR2QNr7ua6xEL226N0zRVeDI.jpg'),
    (1406492, 'La venganza del Charro Negro', 'Después de varios años, el temible Charro Negro regresa con un nuevo propósito: vengarse de Leo San Juan y cobrar una deuda que ha quedado pendiente. Para lograrlo, liberará a algunas de las criaturas y leyendas sobrenaturales que Leo ha enfrentado a lo largo de sus aventuras, obligándolo a reencontrarse con sus antiguos enemigos. Pero esta vez, el Charro Negro tiene un objetivo mucho más personal: su hermano, Nando. Mientras las leyendas se desatan y el peligro crece, Leo deberá proteger a su hermano y reunir nuevamente a sus amigos para descubrir el verdadero plan del Charro Negro. En una aventura que llevará al grupo al límite, Leo tendrá que enfrentarse una vez más a las criaturas de su pasado y descubrir que, para derrotar al Charro Negro, no solo tendrá que demostrar su valentía, sino luchar por aquello que más quiere.', 90, 'Animación', 'N/D', 'B', 'EN_CARTELERA', '/in3F0moyJ5EDpwRmXRFV9UVac1B.jpg'),
    (1437696, 'Tierra de Mi Padre', 'En 1949, el escritor alemán Thomas Mann y su hija Erika emprenden un viaje por carretera a través de una Alemania en ruinas, desde Fráncfort —bajo dominio estadounidense— hasta Weimar —bajo control soviético—.', 90, 'Drama', 'N/D', 'B', 'EN_CARTELERA', '/7VjwmvDG5mksJBXMcmK6PudqH88.jpg');
UPDATE peliculas SET estatus='EN_CARTELERA' WHERE id=3;
-- Al menos 4 horarios por pelicula durante los proximos 15 dias.
INSERT INTO funciones (pelicula_id, sala_id, fecha_hora, idioma, formato, precio_base) VALUES
    (1, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 1 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 95.00),
    (1, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 4 DAY + INTERVAL '14:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (1, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 8 DAY + INTERVAL '17:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (1, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 12 DAY + INTERVAL '20:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 95.00),
    (2, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 1 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (2, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 5 DAY + INTERVAL '14:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 95.00),
    (2, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 9 DAY + INTERVAL '17:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (2, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 13 DAY + INTERVAL '20:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (3, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 2 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (3, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 6 DAY + INTERVAL '14:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (3, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 10 DAY + INTERVAL '17:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 95.00),
    (3, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 14 DAY + INTERVAL '20:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (4, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 3 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 95.00),
    (4, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 7 DAY + INTERVAL '14:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (4, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 11 DAY + INTERVAL '17:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (4, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 1 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 95.00),
    (5, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 4 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (5, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 8 DAY + INTERVAL '14:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 95.00),
    (5, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 12 DAY + INTERVAL '17:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (5, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 1 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (6, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 5 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (6, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 9 DAY + INTERVAL '14:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (6, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 13 DAY + INTERVAL '17:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 95.00),
    (6, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 2 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (7, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 6 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 95.00),
    (7, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 10 DAY + INTERVAL '14:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (7, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 14 DAY + INTERVAL '17:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (7, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 3 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 95.00),
    (8, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 7 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (8, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 11 DAY + INTERVAL '14:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 95.00),
    (8, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 1 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (8, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 4 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (9, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 8 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (9, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 12 DAY + INTERVAL '14:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (9, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 1 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 95.00),
    (9, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 5 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (10, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 9 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 95.00),
    (10, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 13 DAY + INTERVAL '14:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (10, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 2 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (10, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 6 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 95.00),
    (11, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 10 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (11, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 14 DAY + INTERVAL '14:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 95.00),
    (11, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 3 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (11, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 7 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (12, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 11 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (12, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 1 DAY + INTERVAL '14:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (12, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 4 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 95.00),
    (12, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 8 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (13, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 12 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 95.00),
    (13, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 1 DAY + INTERVAL '14:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (13, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 5 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (13, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 9 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 95.00),
    (14, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 13 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (14, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 2 DAY + INTERVAL '14:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 95.00),
    (14, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 6 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (14, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 10 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (15, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 14 DAY + INTERVAL '11:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 95.00),
    (15, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 3 DAY + INTERVAL '14:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (15, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 7 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 95.00),
    (15, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 11 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 95.00),
    (16, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 1 DAY + INTERVAL '11:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 120.00),
    (16, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 4 DAY + INTERVAL '14:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (16, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 8 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (16, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 12 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 120.00),
    (17, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 1 DAY + INTERVAL '11:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (17, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 5 DAY + INTERVAL '14:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 120.00),
    (17, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 9 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (17, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 13 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (18, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 2 DAY + INTERVAL '11:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (18, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 6 DAY + INTERVAL '14:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (18, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 10 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 120.00),
    (18, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 14 DAY + INTERVAL '20:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (19, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 3 DAY + INTERVAL '11:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 120.00),
    (19, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 7 DAY + INTERVAL '14:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (19, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 11 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (19, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 1 DAY + INTERVAL '20:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 120.00),
    (20, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 4 DAY + INTERVAL '11:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (20, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 8 DAY + INTERVAL '14:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 120.00),
    (20, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 12 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (20, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 1 DAY + INTERVAL '20:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 120.00),
    (21, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 5 DAY + INTERVAL '11:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (21, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 9 DAY + INTERVAL '14:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (21, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 13 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 120.00),
    (21, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 2 DAY + INTERVAL '20:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 120.00),
    (22, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 6 DAY + INTERVAL '11:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 120.00),
    (22, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 10 DAY + INTERVAL '14:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (22, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 14 DAY + INTERVAL '17:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (22, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 3 DAY + INTERVAL '20:30' HOUR_MINUTE, 'SUBTITULADA', 'TRES_D', 120.00),
    (23, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 7 DAY + INTERVAL '11:30' HOUR_MINUTE, 'DOBLADA', 'DOS_D', 120.00),
    (23, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 11 DAY + INTERVAL '14:30' HOUR_MINUTE, 'DOBLADA', 'TRES_D', 120.00),
    (23, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 1 DAY + INTERVAL '17:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 120.00),
    (23, 2, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')) + INTERVAL 4 DAY + INTERVAL '20:30' HOUR_MINUTE, 'SUBTITULADA', 'DOS_D', 120.00);
