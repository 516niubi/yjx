package com.yjx;

import com.yjx.pojo.User;
import com.yjx.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class PhoneRepairApplicationTestsRquest {

    /**
     * 做测试
     */
    @Autowired
    private UserService userService;
//    @Autowired
//    private ManageService manageService;
    @Test
    void testLink(){
        List<User> list = userService.list();
        for (User user : list) {
            System.out.println(user);
        }
//        List<RepairRequest> list1 = manageService.list();
//        for (RepairRequest repairRequest : list1) {
//            System.out.println(repairRequest);
//        }
        System.out.println("测试连接成功");
    }

}