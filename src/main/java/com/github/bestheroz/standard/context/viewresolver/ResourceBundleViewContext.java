package com.github.bestheroz.standard.context.viewresolver;

import com.github.bestheroz.standard.common.file.excel.ExcelService;
import com.github.bestheroz.standard.common.file.excel.HugeExcelService;
import com.github.bestheroz.standard.common.file.pdf.PdfService;
import com.github.bestheroz.standard.context.abstractview.AbstractDownloadView;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.view.BeanNameViewResolver;

// Spring 6 removed ResourceBundleViewResolver: the views formerly declared in properties/views.properties are registered as beans
// under the same view names and resolved by name with the same (highest) order.
@Configuration
public class ResourceBundleViewContext {

    @Bean(name = "resourceBundleViewResolver")
    public BeanNameViewResolver getResourceBundleViewResolver() {
        final BeanNameViewResolver beanNameViewResolver = new BeanNameViewResolver();
        beanNameViewResolver.setOrder(0);

        return beanNameViewResolver;
    }

    @Bean(name = PdfService.VIEW_NAME)
    public PdfService getPdfView() {
        return new PdfService();
    }

    @Bean(name = ExcelService.VIEW_NAME)
    public ExcelService getExcelView() {
        return new ExcelService();
    }

    @Bean(name = HugeExcelService.VIEW_NAME)
    public HugeExcelService getHugeExcelView() {
        return new HugeExcelService();
    }

    @Bean(name = AbstractDownloadView.VIEW_NAME)
    public AbstractDownloadView getDownloadView() {
        return new AbstractDownloadView();
    }
}
