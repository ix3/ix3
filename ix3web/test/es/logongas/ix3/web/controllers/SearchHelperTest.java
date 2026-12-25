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

import es.logongas.ix3.core.Order;
import es.logongas.ix3.dao.metadata.MetaData;
import es.logongas.ix3.web.json.beanmapper.BeanMapper;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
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
