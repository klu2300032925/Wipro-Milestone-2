package com.vehiclerental.service;

import com.vehiclerental.dto.VehicleDtos.BrandRequest;
import com.vehiclerental.dto.VehicleDtos.CategoryRequest;
import com.vehiclerental.entity.VehicleBrand;
import com.vehiclerental.entity.VehicleCategory;
import com.vehiclerental.exception.ConflictException;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.repository.VehicleBrandRepository;
import com.vehiclerental.repository.VehicleCategoryRepository;
import com.vehiclerental.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryBrandService {

    private final VehicleCategoryRepository categoryRepo;
    private final VehicleBrandRepository brandRepo;
    private final VehicleRepository vehicleRepo;

    public CategoryBrandService(VehicleCategoryRepository categoryRepo,
                                VehicleBrandRepository brandRepo,
                                VehicleRepository vehicleRepo) {
        this.categoryRepo = categoryRepo;
        this.brandRepo = brandRepo;
        this.vehicleRepo = vehicleRepo;
    }

    public List<VehicleCategory> getActiveCategories() {
        return categoryRepo.findByActiveTrueOrderByNameAsc();
    }

    public List<VehicleCategory> getAllCategories() {
        return categoryRepo.findAllByOrderByNameAsc();
    }

    @Transactional
    public VehicleCategory createCategory(CategoryRequest req) {
        String name = req.getName().trim();
        if (categoryRepo.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Category '" + name + "' already exists.");
        }
        VehicleCategory cat = new VehicleCategory();
        cat.setName(name);
        cat.setDescription(req.getDescription());
        cat.setActive(req.getActive() == null || req.getActive());
        return categoryRepo.save(cat);
    }

    @Transactional
    public VehicleCategory updateCategory(Long id, CategoryRequest req) {
        VehicleCategory cat = categoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
        String name = req.getName().trim();
        if (!cat.getName().equalsIgnoreCase(name) && categoryRepo.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Category '" + name + "' already exists.");
        }
        cat.setName(name);
        cat.setDescription(req.getDescription());
        if (req.getActive() != null) cat.setActive(req.getActive());
        return categoryRepo.save(cat);
    }

    @Transactional
    public void deleteCategory(Long id) {
        VehicleCategory cat = categoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
        if (vehicleRepo.existsByCategoryId(id)) {
            throw new ConflictException("Cannot delete category because vehicles are assigned to it.");
        }
        categoryRepo.delete(cat);
    }

    public List<VehicleBrand> getActiveBrands() {
        return brandRepo.findByActiveTrueOrderByNameAsc();
    }

    public List<VehicleBrand> getAllBrands() {
        return brandRepo.findAllByOrderByNameAsc();
    }

    @Transactional
    public VehicleBrand createBrand(BrandRequest req) {
        String name = req.getName().trim();
        if (brandRepo.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Brand '" + name + "' already exists.");
        }
        VehicleBrand brand = new VehicleBrand();
        brand.setName(name);
        brand.setCountry(req.getCountry());
        brand.setDescription(req.getDescription());
        brand.setActive(req.getActive() == null || req.getActive());
        return brandRepo.save(brand);
    }

    @Transactional
    public VehicleBrand updateBrand(Long id, BrandRequest req) {
        VehicleBrand brand = brandRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found."));
        String name = req.getName().trim();
        if (!brand.getName().equalsIgnoreCase(name) && brandRepo.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Brand '" + name + "' already exists.");
        }
        brand.setName(name);
        brand.setCountry(req.getCountry());
        brand.setDescription(req.getDescription());
        if (req.getActive() != null) brand.setActive(req.getActive());
        return brandRepo.save(brand);
    }

    @Transactional
    public void deleteBrand(Long id) {
        VehicleBrand brand = brandRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found."));
        if (vehicleRepo.existsByBrandId(id)) {
            throw new ConflictException("Cannot delete brand because vehicles are assigned to it.");
        }
        brandRepo.delete(brand);
    }
}
