docker exec kafka-1 kafka-topics --bootstrap-server kafka-1:29092 --list
docker exec kafka-1 kafka-topics --bootstrap-server kafka-1:29092 --describe --topic colegio.notas.eventos
docker exec kafka-1 kafka-topics --bootstrap-server kafka-1:29092 --create --topic prueba --partitions 3 --replication-factor 3
docker exec kafka-1 kafka-configs --bootstrap-server kafka-1:29092 --alter --entity-type topics --entity-name prueba --add-config retention.ms=86400000
docker exec kafka-1 kafka-consumer-groups --bootstrap-server kafka-1:29092 --list
docker exec kafka-1 kafka-consumer-groups --bootstrap-server kafka-1:29092 --describe --group comunicacion-notificaciones
