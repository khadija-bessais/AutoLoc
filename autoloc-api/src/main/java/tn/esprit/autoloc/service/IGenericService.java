package tn.esprit.autoloc.service;

public interface IGenericService<T, I>
        extends IRead<T, I>, IWrite<T, I>, ICheck<T> {
}