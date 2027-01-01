package com.pot.sparkhub.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ShippingMapper {
    @Select("SELECT COUNT(*) FROM backing WHERE id = #{id} AND backer_id = #{userId} AND status IN (0, 1)")
    int ownsBacking(@Param("id") Long id, @Param("userId") Long userId);

    @Select("SELECT recipient_name AS recipientName, phone, address, shipping_status AS shippingStatus, " +
            "carrier, tracking_code AS trackingCode FROM backing_shipping WHERE backing_id = #{id}")
    Map<String, Object> find(Long id);

    // Chỉ sửa được địa chỉ khi chưa gửi hàng
    @Update("UPDATE backing_shipping SET recipient_name = #{name}, phone = #{phone}, address = #{address} " +
            "WHERE backing_id = #{id} AND shipping_status = 0")
    int updateAddress(@Param("id") Long id, @Param("name") String name,
                      @Param("phone") String phone, @Param("address") String address);

    @Insert("INSERT INTO backing_shipping (backing_id, recipient_name, phone, address) " +
            "VALUES (#{id}, #{name}, #{phone}, #{address})")
    void insert(@Param("id") Long id, @Param("name") String name,
                @Param("phone") String phone, @Param("address") String address);

    @Select("SELECT COUNT(*) FROM project WHERE id = #{projectId} AND creator_id = #{userId}")
    int ownsProject(@Param("projectId") Long projectId, @Param("userId") Long userId);

    // Chỉ liệt kê đơn đã thanh toán (status = 1)
    @Select("SELECT b.id AS backingId, u.username, r.title AS rewardTitle, b.backing_amount AS amount, " +
            "s.recipient_name AS recipientName, s.phone, s.address, COALESCE(s.shipping_status, 0) AS shippingStatus, " +
            "s.carrier, s.tracking_code AS trackingCode " +
            "FROM backing b JOIN [user] u ON u.id = b.backer_id " +
            "JOIN project_reward r ON r.id = b.reward_id " +
            "LEFT JOIN backing_shipping s ON s.backing_id = b.id " +
            "WHERE b.project_id = #{projectId} AND b.status = 1 ORDER BY b.id")
    List<Map<String, Object>> supporters(Long projectId);

    // Chỉ khi đơn thuộc dự án, đã thanh toán, đã có địa chỉ và dự án gọi vốn thành công
    @Update("UPDATE s SET shipping_status = #{status}, carrier = #{carrier}, tracking_code = #{code} " +
            "FROM backing_shipping s JOIN backing b ON b.id = s.backing_id JOIN project p ON p.id = b.project_id " +
            "WHERE s.backing_id = #{id} AND b.project_id = #{projectId} AND b.status = 1 AND p.status = 2")
    int ship(@Param("projectId") Long projectId, @Param("id") Long id, @Param("status") int status,
             @Param("carrier") String carrier, @Param("code") String code);

    @Select("SELECT backer_id FROM backing WHERE id = #{id}")
    Long backerId(Long id);
}
