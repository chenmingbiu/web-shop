package com.chenmingbiu.shop.service;

import com.chenmingbiu.shop.dao.AddressDao;
import com.chenmingbiu.shop.exception.BusinessException;
import com.chenmingbiu.shop.model.Address;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 收货地址业务：列表、校验后保存、越权校验。
 */
@Service
public class AddressService {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+\\-]{6,20}$");

    private final AddressDao addressDao;

    public AddressService(AddressDao addressDao) {
        this.addressDao = addressDao;
    }

    /** 查询某用户的全部收货地址 */
    public List<Address> listByUser(long userId) {
        return addressDao.findByUser(userId);
    }

    /** 取属于该用户的地址，不属于则按“不存在”处理（防越权） */
    public Address getOwned(long userId, long addressId) {
        return addressDao.findByIdAndUser(addressId, userId)
                .orElseThrow(() -> new BusinessException("收货地址不存在"));
    }

    /** 校验并保存新地址 */
    public Address create(long userId, Address address) {
        normalizeAndValidate(address);
        address.setUserId(userId);
        addressDao.insert(address);
        return address;
    }

    /** 去首尾空白并校验各字段，不合法抛 BusinessException */
    private static void normalizeAndValidate(Address a) {
        a.setReceiver(normalize(a.getReceiver()));
        a.setPhone(normalize(a.getPhone()));
        a.setProvince(normalize(a.getProvince()));
        a.setCity(normalize(a.getCity()));
        a.setDetail(normalize(a.getDetail()));

        if (a.getReceiver().isEmpty()) {
            throw new BusinessException("请输入收货人姓名");
        }
        if (a.getReceiver().length() > 50) {
            throw new BusinessException("收货人姓名过长");
        }
        if (!PHONE_PATTERN.matcher(a.getPhone()).matches()) {
            throw new BusinessException("请输入正确的联系电话");
        }
        if (a.getProvince().isEmpty() || a.getCity().isEmpty()) {
            throw new BusinessException("请输入省份和城市");
        }
        if (a.getDetail().isEmpty()) {
            throw new BusinessException("请输入详细地址");
        }
        if (a.getDetail().length() > 200) {
            throw new BusinessException("详细地址过长");
        }
    }

    /** null 安全地去除首尾空白 */
    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
