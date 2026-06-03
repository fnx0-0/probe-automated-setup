/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.model;

import com.ikon.probe.model.Operation;

public class Callback {
    public Object execute(Object object, Operation operation) {
        return operation.execute(object);
    }
}
