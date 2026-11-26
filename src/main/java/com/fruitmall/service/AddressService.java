package com.fruitmall.service;

import com.fruitmall.entity.Address;
import com.fruitmall.mapper.AddressMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressService {

    private final AddressMapper addressMapper;

    public AddressService(AddressMapper addressMapper) {
        this.addressMapper = addressMapper;
    }

    public List<Address> listByUser(Long userId) {
        return addressMapper.listByUser(userId);
    }

    /** 结算页默认带出常用地址，没有就用空表单 */
    public Address defaultOf(Long userId) {
        List<Address> list = addressMapper.listByUser(userId);
        return list.isEmpty() ? null : list.get(0);
    }
}
