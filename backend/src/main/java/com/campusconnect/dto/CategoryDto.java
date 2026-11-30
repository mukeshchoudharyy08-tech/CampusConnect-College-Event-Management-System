package com.campusconnect.dto;

import com.campusconnect.entity.EventCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CategoryDto {

    public static class CategoryRequest {
        @NotBlank(message = "Category name is required")
        @Size(min = 2, max = 80, message = "Category name must be between 2 and 80 characters")
        private String name;

        @Size(max = 255)
        private String description;

        private String icon;
        private String color;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getIcon() { return icon; }
        public void setIcon(String icon) { this.icon = icon; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
    }

    public static class CategoryResponse {
        private Long id;
        private String name;
        private String description;
        private String icon;
        private String color;
        private long eventCount;

        public static CategoryResponse fromEntity(EventCategory c, long eventCount) {
            CategoryResponse r = new CategoryResponse();
            r.setId(c.getId());
            r.setName(c.getName());
            r.setDescription(c.getDescription());
            r.setIcon(c.getIcon());
            r.setColor(c.getColor());
            r.setEventCount(eventCount);
            return r;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getIcon() { return icon; }
        public void setIcon(String icon) { this.icon = icon; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
        public long getEventCount() { return eventCount; }
        public void setEventCount(long eventCount) { this.eventCount = eventCount; }
    }
}
