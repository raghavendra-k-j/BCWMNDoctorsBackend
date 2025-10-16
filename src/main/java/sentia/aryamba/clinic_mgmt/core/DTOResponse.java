package sentia.aryamba.clinic_mgmt.core;

public abstract class DTOResponse<T extends TableObj> {

    // Generic abstract method
    public abstract DTOResponse<?> response(T obj);
}
