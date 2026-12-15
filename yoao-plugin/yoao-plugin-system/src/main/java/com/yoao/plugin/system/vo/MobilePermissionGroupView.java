package com.yoao.plugin.system.vo;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class MobilePermissionGroupView {

    private String code;

    private String name;

    private List<MobilePermissionMethodView> children = new ArrayList<MobilePermissionMethodView>();
}
