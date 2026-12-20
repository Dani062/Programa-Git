FROM ubuntu:24.04
ENV DEBIAN_FRONTEND=noninteractive
RUN apt-get update && apt-get install -y apache2 php libapache2-mod-php php-mysql && rm -rf /var/lib/apt/lists/* && rm /var/www/html/index.html
COPY index.php /var/www/html/
EXPOSE 80
CMD ["apache2ctl", "-D", "FOREGROUND"]
