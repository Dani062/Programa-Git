#!/bin/bash
# SISE - Evidencia GA10-220501097-AA5-EV01
# Uso: sudo bash sise.sh vm | ver-vm | docker | ver-docker
set -e
RAW=https://raw.githubusercontent.com/Dani062/Programa-Git/master/despliegue
titulo(){ echo; echo "=================================================="; echo " $1"; echo "=================================================="; }
pausa(){ echo; read -p ">> Pulsa Enter para continuar..." _; clear; }

case "$1" in
vm)
  titulo "1/4 Actualizando paquetes de Ubuntu"
  apt-get update
  titulo "2/4 Instalando Apache, MySQL y PHP"
  DEBIAN_FRONTEND=noninteractive apt-get install -y apache2 mysql-server php libapache2-mod-php php-mysql curl
  systemctl enable --now apache2 mysql
  titulo "3/4 Creando la base de datos de SISE"
  curl -sL $RAW/sise.sql -o /tmp/sise.sql
  mysql < /tmp/sise.sql
  mysql -e "CREATE USER IF NOT EXISTS 'sise_app'@'localhost' IDENTIFIED BY 'SiseApp2026'; GRANT ALL ON sise.* TO 'sise_app'@'localhost'; FLUSH PRIVILEGES;"
  titulo "4/4 Publicando la pagina de SISE en Apache"
  curl -sL $RAW/index.php -o /var/www/html/index.php
  rm -f /var/www/html/index.html
  systemctl restart apache2
  titulo "LISTO: maquina virtual configurada. Ejecuta: sudo bash sise.sh ver-vm"
  ;;
ver-vm)
  clear
  titulo "Sistema operativo"; lsb_release -a 2>/dev/null; uname -r; hostname -I
  titulo "Versiones"; apache2 -v; mysql --version; php -v | head -1
  pausa
  titulo "Estado del servicio Apache"; systemctl status apache2 --no-pager | head -12
  pausa
  titulo "Estado del servicio MySQL"; systemctl status mysql --no-pager | head -12
  pausa
  titulo "Puertos escuchando (80 Apache, 3306 MySQL)"; ss -tlnp | grep -E ':80 |:3306 '
  titulo "Base de datos sise"; mysql -e "SHOW DATABASES; USE sise; SHOW TABLES; SELECT * FROM aprendiz;"
  pausa
  titulo "Respuesta de Apache (curl http://localhost)"; curl -s http://localhost | sed 's/<[^>]*>/ /g' | tr -s ' ' | grep -v '^ *$' | head -20
  ;;
docker)
  titulo "1/4 Instalando Docker"
  apt-get update
  DEBIAN_FRONTEND=noninteractive apt-get install -y docker.io docker-compose-v2
  systemctl enable --now docker
  usermod -aG docker ${SUDO_USER:-daniela}
  titulo "2/4 Descargando archivos del proyecto (Dockerfile, compose, SQL, PHP)"
  mkdir -p /opt/sise-docker && cd /opt/sise-docker
  for f in Dockerfile docker-compose.yml sise.sql index.php; do curl -sL $RAW/docker/$f -o $f; done
  ls -l
  titulo "3/4 Construyendo y levantando los contenedores"
  docker compose up -d --build
  titulo "4/4 Esperando a que MySQL inicie (40 s)"
  sleep 40
  docker compose ps
  titulo "LISTO: contenedores en ejecucion. Ejecuta: sudo bash sise.sh ver-docker"
  ;;
ver-docker)
  cd /opt/sise-docker; clear
  titulo "Version de Docker"; docker --version; docker compose version
  titulo "Contenedores en ejecucion"; docker ps --format 'table {{.Names}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}'
  pausa
  titulo "Imagenes"; docker images
  titulo "Archivo docker-compose.yml"; cat docker-compose.yml
  pausa
  titulo "Contenedor web: sistema operativo y Apache"; docker exec sise-apache bash -c 'grep PRETTY /etc/os-release; apache2 -v | head -1'
  titulo "Contenedor MySQL: base de datos sise"; docker exec sise-mysql mysql -usise_app -pSiseApp2026 sise -e "SHOW TABLES; SELECT * FROM aprendiz;" 2>/dev/null
  pausa
  titulo "Respuesta del contenedor Apache (curl http://localhost:8081)"; curl -s http://localhost:8081 | sed 's/<[^>]*>/ /g' | tr -s ' ' | grep -v '^ *$' | head -20
  ;;
*) echo "Uso: sudo bash sise.sh vm | ver-vm | docker | ver-docker";;
esac
