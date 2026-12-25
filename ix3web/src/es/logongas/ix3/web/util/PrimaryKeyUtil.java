/*
 * Copyright 2026 logongas.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package es.logongas.ix3.web.util;

/**
 * Utilidades sobre las claves primarias que vienen desde la Web
 *
 * @author logongas
 */
public final class PrimaryKeyUtil {

    private PrimaryKeyUtil() {
    }

    /**
     * Indica si una clave primaria está vacía, es decir que la entidad aun no existe en la base de datos.
     *
     * @param primaryKey El valor de la clave primaria
     * @return true si es null, 0 o una cadena vacía
     */
    public static boolean isEmpty(Object primaryKey) {
        if (primaryKey == null) {
            return true;
        }
        if (primaryKey instanceof Number) {
            return ((Number) primaryKey).longValue() == 0;
        }
        if (primaryKey instanceof String) {
            return ((String) primaryKey).trim().isEmpty();
        }

        return false;
    }

}
