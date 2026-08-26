/*
 * Firma Digital: API
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package ec.gob.firmadigital.api;

/**
 *
 * @author Misael Fernández
 */
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;

@Provider
public class RequestSizeFilter implements ContainerRequestFilter {

    /**
     * Application Configuracion using System Properties.
     *
     * Se debe almacenar en el archivo de configuracion del servidor WildFly
     * (standalone.xml):
     *
     * <property name="firmadigital-api-mobile.appverificardocumento.request.size" value= "XX" />
     * <property name="firmadigital-api-mobile.appvalidarcertificadodigital.request.size" value= "XX" />
     * <property name="firmadigital-api-mobile.appfirmardocumento.request.size" value= "XX" />
     * <property name="firmadigital-api-mobile.appfirmardocumentotransversal.request.size" value= "XX" />
     * <property name="firmadigital-api.request.size" value= "XX" />
     *
     * Nombre de las propiedades que contiene el servicio web (valor en KB)
     */
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String requestSizeSystemProperty;
        switch (requestContext.getUriInfo().getMatchedURIs().get(0)) {
            case "appverificardocumento" -> {
                requestSizeSystemProperty = "firmadigital-api-mobile.appverificardocumento.request.size";
            }
            case "appvalidarcertificadodigital" -> {
                requestSizeSystemProperty = "firmadigital-api-mobile.appvalidarcertificadodigital.request.size";
            }
            case "appfirmardocumento" -> {
                requestSizeSystemProperty = "firmadigital-api-mobile.appfirmardocumento.request.size";
            }
            case "appfirmardocumentotransversal" -> {
                requestSizeSystemProperty = "firmadigital-api-mobile.appfirmardocumentotransversal.request.size";
            }
            default -> {
                requestSizeSystemProperty = "firmadigital-api.request.size";
            }
        }
        int maxRequestSize = (System.getProperty(requestSizeSystemProperty)) != null
                ? Integer.parseInt(System.getProperty(requestSizeSystemProperty)) : 512000;//KB
        long contentLength = requestContext.getLength();
        if (requestContext.getMethod().equals("POST")
                && contentLength > (maxRequestSize * 1024)) {//KB to BYTE
            requestContext.abortWith(Response.status(Response.Status.REQUEST_ENTITY_TOO_LARGE)
                    .entity("La solicitud no puede exceder los " + maxRequestSize / 1024 + " MB - api")//KB to MB
                    .build());
        }
    }
}
