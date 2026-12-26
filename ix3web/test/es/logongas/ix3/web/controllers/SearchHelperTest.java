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
package es.logongas.ix3.web.controllers;

import es.logongas.ix3.businessprocess.CRUDBusinessProcess;
import es.logongas.ix3.businessprocess.CRUDBusinessProcessFactory;
import es.logongas.ix3.core.BusinessException;
import es.logongas.ix3.core.Order;
import es.logongas.ix3.core.Principal;
import es.logongas.ix3.core.conversion.Conversion;
import es.logongas.ix3.dao.metadata.MetaData;
import es.logongas.ix3.dao.metadata.MetaType;
import es.logongas.ix3.web.json.beanmapper.BeanMapper;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author logongas
 */
public class SearchHelperTest {

    public static class Entidad {

        public String getNombre() {
            return null;
        }

        public void setNombre(String nombre) {
        }

        public String getPassword() {
            return null;
        }

        public void setPassword(String password) {
        }
    }

    @Test
    public void testGetOrdersDescartaCamposOcultos() {
        BeanMapper beanMapper = new BeanMapper(Entidad.class, "password", null);

        List<Order> orders = new SearchHelper().getOrders(getMetaData(), "password desc,nombre asc", beanMapper);

        assertEquals(1, orders.size());
        assertEquals("nombre", orders.get(0).getFieldName());
    }

    @Test
    public void testGetOrdersSinBeanMapper() {
        assertEquals(2, new SearchHelper().getOrders(getMetaData(), "password desc,nombre asc", null).size());
    }

    @Test
    public void testGetPropertiesFromParametersLeeConPermisos() throws Exception {
        Principal principal = createProxy(Principal.class, Collections.<String, Object>emptyMap());
        Entidad entidad = new Entidad();

        for (String propertyName : new String[]{"padre.id", "padre"}) {
            Map<String, Object> properties = getPropertiesFromParameters(principal, propertyName, entidad);

            assertEquals(1, properties.size());
            assertSame(entidad, properties.get("padre"));
        }
    }

    @Test
    public void testGetPropertiesFromParametersSinPermisos() throws Exception {
        for (String propertyName : new String[]{"padre.id", "padre"}) {
            BusinessException sinPermiso = new BusinessException("Sin permiso");
            try {
                getPropertiesFromParameters(null, propertyName, sinPermiso);
                fail("Se ha leido la entidad sin tener permiso:" + propertyName);
            } catch (BusinessException ex) {
                assertSame(sinPermiso, ex);
            }
        }
    }

    /**
     * Llama a getPropertiesFromParameters con el id 25 de la entidad "padre"
     *
     * @param readResult Lo que retorna el read del proceso de negocio. Si es una excepción, la lanza.
     */
    private Map<String, Object> getPropertiesFromParameters(final Principal principal, String propertyName, final Object readResult) throws Exception {
        final Map<String, Object> idResults = new HashMap<String, Object>();
        idResults.put("getMetaType", MetaType.Scalar);
        idResults.put("isCollection", false);
        idResults.put("getType", Integer.class);
        final MetaData idMetaData = createProxy(MetaData.class, idResults);

        final Map<String, Object> padreResults = new HashMap<String, Object>();
        padreResults.put("getMetaType", MetaType.Entity);
        padreResults.put("isCollection", false);
        padreResults.put("getType", Entidad.class);
        padreResults.put("getPrimaryKeyPropertyName", "id");
        padreResults.put("getPropertyMetaData", idMetaData);
        final MetaData padreMetaData = createProxy(MetaData.class, padreResults);

        MetaData metaData = (MetaData) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{MetaData.class}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                return args[0].equals("padre") ? padreMetaData : idMetaData;
            }
        });

        CRUDBusinessProcess crudBusinessProcess = (CRUDBusinessProcess) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{CRUDBusinessProcess.class}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                assertEquals("read", method.getName());
                CRUDBusinessProcess.ReadArguments readArguments = (CRUDBusinessProcess.ReadArguments) args[0];
                assertSame(principal, readArguments.principal);
                assertEquals(25, readArguments.id);

                if (readResult instanceof Throwable) {
                    throw (Throwable) readResult;
                }
                return readResult;
            }
        });

        SearchHelper searchHelper = new SearchHelper();
        setField(searchHelper, "conversion", createProxy(Conversion.class, Collections.<String, Object>singletonMap("convertFromString", 25)));
        setField(searchHelper, "crudBusinessProcessFactory", createProxy(CRUDBusinessProcessFactory.class, Collections.<String, Object>singletonMap("getBusinessProcess", crudBusinessProcess)));

        return searchHelper.getPropertiesFromParameters(principal, metaData, Collections.singletonMap(propertyName, new String[]{"25"}), null);
    }

    private void setField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    /**
     * Crea un objeto cuyos métodos retornan los valores indicados
     */
    private <T> T createProxy(Class<T> type, final Map<String, Object> results) {
        return type.cast(Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{type}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                if (results.containsKey(method.getName())) {
                    return results.get(method.getName());
                }
                throw new UnsupportedOperationException(method.getName());
            }
        }));
    }

    private MetaData getMetaData() {
        final Map<String, MetaData> properties = new HashMap<String, MetaData>();
        MetaData metaData = (MetaData) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{MetaData.class}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                if (method.getName().equals("getPropertiesMetaData")) {
                    return properties;
                } else if (method.getName().equals("getType")) {
                    return Entidad.class;
                } else if (method.getName().equals("toString")) {
                    return "Entidad";
                }
                throw new UnsupportedOperationException(method.getName());
            }
        });
        properties.put("nombre", metaData);
        properties.put("password", metaData);

        return metaData;
    }

}
