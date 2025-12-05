package com.example.customer_api.service;

import com.example.customer_api.dto.CustomerRequestDTO;
import com.example.customer_api.dto.CustomerResponseDTO;
import com.example.customer_api.entity.Customer;
import com.example.customer_api.entity.Customer.CustomerStatus;
import com.example.customer_api.exception.DuplicateResourceException;
import com.example.customer_api.exception.ResourceNotFoundException;
import com.example.customer_api.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.customer_api.dto.CustomerUpdateDTO;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {
    
    private final CustomerRepository customerRepository;
    
    @Autowired
    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    @Override
    public List<CustomerResponseDTO> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public CustomerResponseDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return convertToResponseDTO(customer);
    }
    
    @Override
    public CustomerResponseDTO createCustomer(CustomerRequestDTO requestDTO) {
        // Check for duplicates
        if (customerRepository.existsByCustomerCode(requestDTO.getCustomerCode())) {
            throw new DuplicateResourceException("Customer code already exists: " + requestDTO.getCustomerCode());
        }
        
        if (customerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + requestDTO.getEmail());
        }
        
        // Convert DTO to Entity
        Customer customer = convertToEntity(requestDTO);
        
        // Save to database
        Customer savedCustomer = customerRepository.save(customer);
        
        // Convert Entity to Response DTO
        return convertToResponseDTO(savedCustomer);
    }
    
    @Override
    public CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO requestDTO) {
        Customer existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        
        // Check if email is being changed to an existing one
        if (!existingCustomer.getEmail().equals(requestDTO.getEmail()) 
            && customerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + requestDTO.getEmail());
        }
        
        // Update fields
        existingCustomer.setFullName(requestDTO.getFullName());
        existingCustomer.setEmail(requestDTO.getEmail());
        existingCustomer.setPhone(requestDTO.getPhone());
        existingCustomer.setAddress(requestDTO.getAddress());
        
        // Don't update customerCode (immutable)
        
        Customer updatedCustomer = customerRepository.save(existingCustomer);
        return convertToResponseDTO(updatedCustomer);
    }
    
    @Override
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer not found with id: " + id);
        }
        customerRepository.deleteById(id);
    }
    
    @Override
    public List<CustomerResponseDTO> searchCustomers(String keyword) {
        return customerRepository.searchCustomers(keyword)
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
 @Override
    public List<CustomerResponseDTO> getCustomersByStatus(String status) {
        try {
            // Chuyển đổi String sang Enum (ví dụ: "active" -> ACTIVE)
            CustomerStatus customerStatus = CustomerStatus.valueOf(status.toUpperCase());
            
            return customerRepository.findByStatus(customerStatus)
                    .stream()
                    .map(this::convertToResponseDTO)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            // Nếu người dùng nhập sai trạng thái (không phải ACTIVE/INACTIVE), trả về danh sách rỗng
            return List.of(); 
        }
    }
    
    // Helper Methods for DTO Conversion
    
    private CustomerResponseDTO convertToResponseDTO(Customer customer) {
        CustomerResponseDTO dto = new CustomerResponseDTO();
        dto.setId(customer.getId());
        dto.setCustomerCode(customer.getCustomerCode());
        dto.setFullName(customer.getFullName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setAddress(customer.getAddress());
        dto.setStatus(customer.getStatus().toString());
        dto.setCreatedAt(customer.getCreatedAt());
        return dto;
    }
    
    private Customer convertToEntity(CustomerRequestDTO dto) {
        Customer customer = new Customer();
        customer.setCustomerCode(dto.getCustomerCode());
        customer.setFullName(dto.getFullName());
        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setAddress(dto.getAddress());
        return customer;
    }


    @Override
    public List<CustomerResponseDTO> advancedSearch(String name, String email, String status) {
        // 1. Xử lý tham số String rỗng thành null
        String searchName = (name != null && !name.isEmpty()) ? name : null;
        String searchEmail = (email != null && !email.isEmpty()) ? email : null;
        
        // 2. Xử lý Status (String -> Enum)
        CustomerStatus searchStatus = null;
        if (status != null && !status.isEmpty()) {
            try {
                searchStatus = CustomerStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Nếu status không hợp lệ (vd: "abc"), có thể trả về rỗng hoặc bỏ qua filter này
                // Ở đây mình chọn cách trả về rỗng để báo hiệu không tìm thấy
                return List.of(); 
            }
        }

        // 3. Gọi Repository
        List<Customer> customers = customerRepository.searchByCriteria(searchName, searchEmail, searchStatus);
        
        // 4. Convert sang DTO
        return customers.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

   @Override
    public Page<CustomerResponseDTO> getAllCustomers(int page, int size, String sortBy, String sortDir) {
        // 1. Tạo đối tượng Sort
        Sort sort = sortDir.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        
        // 2. Tạo Pageable có chứa thông tin Sort
        Pageable pageable = PageRequest.of(page, size, sort);
        
        // 3. Gọi Repository
        Page<Customer> customerPage = customerRepository.findAll(pageable);
        
        return customerPage.map(this::convertToResponseDTO);
    }

    @Override
    public CustomerResponseDTO partialUpdateCustomer(Long id, CustomerUpdateDTO updateDTO) {
        // 1. Tìm khách hàng
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        // 2. Cập nhật từng trường nếu có dữ liệu gửi lên
        
        // Cập nhật Tên
        if (updateDTO.getFullName() != null) {
            customer.setFullName(updateDTO.getFullName());
        }

        // Cập nhật Email (Cần check trùng)
        if (updateDTO.getEmail() != null) {
            // Nếu email khác email cũ VÀ email mới đã tồn tại trong DB -> Báo lỗi
            if (!customer.getEmail().equals(updateDTO.getEmail()) 
                && customerRepository.existsByEmail(updateDTO.getEmail())) {
                throw new DuplicateResourceException("Email already exists: " + updateDTO.getEmail());
            }
            customer.setEmail(updateDTO.getEmail());
        }

        // Cập nhật SĐT
        if (updateDTO.getPhone() != null) {
            customer.setPhone(updateDTO.getPhone());
        }

        // Cập nhật Địa chỉ
        if (updateDTO.getAddress() != null) {
            customer.setAddress(updateDTO.getAddress());
        }
        
        // Cập nhật Trạng thái
        if (updateDTO.getStatus() != null) {
             try {
                customer.setStatus(CustomerStatus.valueOf(updateDTO.getStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                // Nếu status sai thì bỏ qua hoặc báo lỗi tùy logic (ở đây mình bỏ qua)
            }
        }

        // 3. Lưu và trả về
        Customer updatedCustomer = customerRepository.save(customer);
        return convertToResponseDTO(updatedCustomer);
    }
}
