package com.codenotfound.primefaces;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import org.primefaces.model.DefaultLazyDataModel;
import org.primefaces.model.LazyDataModel;
import org.springframework.data.domain.Sort;

@Named
@RequestScoped
public class CarsView {

  private final LazyDataModel<Car> cars;

  public CarsView(CarRepository carRepository) {
    // the table sorts, filters and pages the cars that the supplier returns
    cars = DefaultLazyDataModel.<Car>builder()
        .valueSupplier(filterBy -> carRepository.findAll(Sort.by("id")))
        .build();
  }

  public LazyDataModel<Car> getCars() {
    return cars;
  }
}
