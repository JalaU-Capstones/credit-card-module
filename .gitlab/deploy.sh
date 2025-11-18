#!/bin/bash

# ==============================================================================
# Script de Despliegue para credit-card-module
# ==============================================================================
#
# Este script se encarga de desplegar el artefacto del módulo
# credit-card-module en el repositorio de paquetes de GitLab.
#
# Utiliza las variables de CI/CD para la autenticación:
# - CREDIT_CARD_MODULE_USER: Usuario para el repositorio Maven.
# - CREDIT_CARD_MODULE_TOKEN: Token de acceso para el repositorio Maven.
#
# El script solo se ejecuta en la rama 'release'.
#
# ==============================================================================

set -e # Termina el script si un comando falla.

echo "Iniciando el despliegue de credit-card-module..."

# Validar que las variables de CI/CD estén definidas.
if [ -z "$CREDIT_CARD_MODULE_USER" ] || [ -z "$CREDIT_CARD_MODULE_TOKEN" ]; then
  echo "Error: Las variables de CI/CD (CREDIT_CARD_MODULE_USER, CREDIT_CARD_MODULE_TOKEN) no están definidas."
  exit 1
fi

# Configurar la autenticación de Maven.
# Se crea un archivo settings.xml temporal para la autenticación.
SETTINGS_XML_PATH="credit-card-module/.gitlab/settings.xml"
cat > ${SETTINGS_XML_PATH} <<EOF
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0
          https://maven.apache.org/xsd/settings-1.0.0.xsd">
    <servers>
        <server>
            <id>74944136</id>
            <username>${CREDIT_CARD_MODULE_USER}</username>
            <password>${CREDIT_CARD_MODULE_TOKEN}</password>
        </server>
    </servers>
</settings>
EOF

echo "Archivo settings.xml creado en ${SETTINGS_XML_PATH}"

# Desplegar el artefacto a GitLab Package Registry.
# Se utiliza el archivo settings.xml para la autenticación.
mvn deploy -s ${SETTINGS_XML_PATH} --batch-mode

echo "Despliegue de credit-card-module completado con éxito."
