package com.mvc.mystore.service;

import com.mvc.mystore.model.Product;
import com.mvc.mystore.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository repo;

    @Override
    public List<Product> getAll() {
        return repo.findAll();
    }

    @Override
    public Product getById(Long id) {
        Optional<Product> o = repo.findById(id);
        return o.orElse(null);
    }

    @Override
    public Product save(Product p) {
        return repo.save(p);
    }

    @Override
    public void delete(Long id) {
        repo.deleteById(id);
    }

    @Override
    public List<Product> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getAll();
        return repo.findByNameContainingIgnoreCase(keyword.trim());
    }
}
