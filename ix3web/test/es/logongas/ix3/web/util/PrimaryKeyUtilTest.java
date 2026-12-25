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

import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author logongas
 */
public class PrimaryKeyUtilTest {

    @Test
    public void testIsEmpty() {
        assertTrue(PrimaryKeyUtil.isEmpty(null));
        assertTrue(PrimaryKeyUtil.isEmpty(0));
        assertTrue(PrimaryKeyUtil.isEmpty(0L));
        assertTrue(PrimaryKeyUtil.isEmpty(""));
        assertTrue(PrimaryKeyUtil.isEmpty("  "));
    }

    @Test
    public void testIsNotEmpty() {
        assertFalse(PrimaryKeyUtil.isEmpty(7));
        assertFalse(PrimaryKeyUtil.isEmpty(-1));
        assertFalse(PrimaryKeyUtil.isEmpty(7L));
        assertFalse(PrimaryKeyUtil.isEmpty("a"));
    }

}
