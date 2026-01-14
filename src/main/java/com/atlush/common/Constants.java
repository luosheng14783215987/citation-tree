package com.atlush.common;

/**
 * 系统常量类
 * 统一管理所有业务常量
 *
 * @author atlush
 */
public final class Constants {
    
    /**
     * 私有构造函数，防止实例化
     */
    private Constants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
    
    /**
     * 引文解析状态常量
     */
    public static final class ResolvedStatus {
        /**
         * 未解析
         */
        public static final Integer UNRESOLVED = 0;
        
        /**
         * 已解析
         */
        public static final Integer RESOLVED = 1;
        
        /**
         * 私有构造函数，防止实例化
         */
        private ResolvedStatus() {
            throw new UnsupportedOperationException("ResolvedStatus class cannot be instantiated");
        }
        
        /**
         * 根据是否有targetPaperId判断是否解析
         *
         * @param targetPaperId 目标论文ID
         * @return 解析状态值：1-已解析，0-未解析
         */
        public static Integer fromTargetPaperId(Long targetPaperId) {
            return targetPaperId != null ? RESOLVED : UNRESOLVED;
        }
        
        /**
         * 判断是否为已解析状态
         *
         * @param value 状态值
         * @return true-已解析，false-未解析或null
         */
        public static boolean isResolved(Integer value) {
            return value != null && value.equals(RESOLVED);
        }
        
        /**
         * 判断是否为未解析状态
         *
         * @param value 状态值
         * @return true-未解析或null，false-已解析
         */
        public static boolean isUnresolved(Integer value) {
            return value == null || value.equals(UNRESOLVED);
        }
    }
    
    /**
     * 论文公开状态常量
     */
    public static final class PaperPublicStatus {
        /**
         * 私有
         */
        public static final Integer PRIVATE = 0;
        
        /**
         * 公开
         */
        public static final Integer PUBLIC = 1;
        
        /**
         * 私有构造函数，防止实例化
         */
        private PaperPublicStatus() {
            throw new UnsupportedOperationException("PaperPublicStatus class cannot be instantiated");
        }
        
        /**
         * 判断是否为公开状态
         *
         * @param value 状态值
         * @return true-公开，false-私有或null
         */
        public static boolean isPublic(Integer value) {
            return value != null && value.equals(PUBLIC);
        }
        
        /**
         * 判断是否为私有状态
         *
         * @param value 状态值
         * @return true-私有或null，false-公开
         */
        public static boolean isPrivate(Integer value) {
            return value == null || value.equals(PRIVATE);
        }
    }
}
