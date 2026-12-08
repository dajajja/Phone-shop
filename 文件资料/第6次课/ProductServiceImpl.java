
import com.alibaba.fastjson.JSON;
import com.vueshop.entity.Product;
import com.vueshop.entity.dto.ProductAddRequest;
import com.vueshop.entity.dto.ProductDTO;
import com.vueshop.mapper.ProductMapper;
import com.vueshop.service.ICategoryService;
import com.vueshop.service.IProductService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
 
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements IProductService {

    private final ProductMapper productMapper;
    private final ICategoryService categoryService;
    // 图片存储路径
    private static final String UPLOAD_DIR = "uploads/images/";
    @Override
    @Transactional
    public ProductDTO addProduct(ProductAddRequest request) {
        // 验证分类是否存在
        if (categoryService.getById(request.getCategoryId()) == null) {
            throw new RuntimeException("分类不存在");
        }
        // 创建商品实体
        Product product = new Product();
        // 复制基本属性
        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategoryId(request.getCategoryId());
        product.setStatus(request.getStatus());
        product.setCreateTime(LocalDateTime.now());
        // 处理主图上传
        if (request.getMainImage() != null && !request.getMainImage().isEmpty()) {
            String mainImagePath = saveImage(request.getMainImage());
            product.setImageUrl(mainImagePath);
        }
        // 处理详情图片上传
        if (request.getDetailImages() != null && !request.getDetailImages().isEmpty()) {
            List<String> detailImagePaths = new ArrayList<>();
            for (MultipartFile image : request.getDetailImages()) {
                if (!image.isEmpty()) {
                    String imagePath = saveImage(image);
                    detailImagePaths.add(imagePath);
                }
            }
            // 将图片路径列表转换为JSON字符串存储
            product.setDetailImages(JSON.toJSONString(detailImagePaths));
        }
        // 保存规格参数
        if (StringUtils.hasText(request.getSpecifications())) {
            product.setSpecifications(request.getSpecifications());
        }
        // 保存商品
        productMapper.insert(product);
        // 转换为DTO返回
        return convertToDTO(product);
    }
    /**
     * 保存图片文件
     */
    private String saveImage(MultipartFile file) {
        try {
            // 创建上传目录
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename != null ?
                    originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
            // 保存文件
            Path filePath = Paths.get(UPLOAD_DIR + uniqueFileName);
            Files.write(filePath, file.getBytes());

            // 返回文件路径（实际项目中应该返回可访问的URL）
            return "/" + UPLOAD_DIR + uniqueFileName;
        } catch (IOException e) {
            throw new RuntimeException("图片上传失败", e);
        }
    }
    /**
     * 将Product实体转换为ProductDTO
     */
    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        BeanUtils.copyProperties(product, dto);

        // 设置分类名称
        if (product.getCategoryId() != null) {
            dto.setCategoryName(categoryService.getById(product.getCategoryId()).getCategoryName());
        }

        // 解析详情图片JSON字符串为List<String>
        if (product.getDetailImages() != null && !product.getDetailImages().isEmpty()) {
            try {
                dto.setDetailImages(JSON.parseArray(product.getDetailImages(), String.class));
            } catch (Exception e) {
                dto.setDetailImages(new ArrayList<>());
            }
        } else {
            dto.setDetailImages(new ArrayList<>());
        }

        // 解析规格参数JSON字符串为Map
        if (product.getSpecifications() != null && !product.getSpecifications().isEmpty()) {
            try {
                dto.setSpecifications(JSON.parseObject(product.getSpecifications(), Map.class));
            } catch (Exception e) {
                dto.setSpecifications(new HashMap<>());
            }
        } else {
            dto.setSpecifications(new HashMap<>());
        }

        return dto;
    }
}