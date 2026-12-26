package com.config;

import java.util.HashMap;
import java.util.Map;

import com.cloudinary.Cloudinary;

public class CloudinaryConfig {
    public static Cloudinary cloudinary;
    public  static Cloudinary getCloudinary(){
        if(cloudinary == null){
            Map<String,Object>config=new HashMap<>();
            config.put("Cloud name","qpzzhvbd");
            config.put("api_key","611888146453697");
            config.put("api_secret","sScZufMA7SNQmNR2v3Av--7MMDM");
            config.put("secure","true");
            cloudinary = new Cloudinary(config);
            
        }
        return cloudinary;
    }
    
}
