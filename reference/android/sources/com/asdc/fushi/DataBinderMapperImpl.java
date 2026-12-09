package com.asdc.fushi;

import android.util.SparseArray;
import android.util.SparseIntArray;
import android.view.View;
import androidx.databinding.DataBinderMapper;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.ViewDataBinding;
import com.asdc.fushi.databinding.ActivityAddDateBindingImpl;
import com.asdc.fushi.databinding.ActivityAddPrinterBindingImpl;
import com.asdc.fushi.databinding.ActivityAlbumEditBindingImpl;
import com.asdc.fushi.databinding.ActivityAutoPoweroffSettingBindingImpl;
import com.asdc.fushi.databinding.ActivityBorderFragmentLayoutBindingImpl;
import com.asdc.fushi.databinding.ActivityCleanModeBindingImpl;
import com.asdc.fushi.databinding.ActivityDialogDeviceListLayoutBindingImpl;
import com.asdc.fushi.databinding.ActivityDialogEditLayoutBindingImpl;
import com.asdc.fushi.databinding.ActivityDialogUndeterminedphotosLayoutBindingImpl;
import com.asdc.fushi.databinding.ActivityDocumentLayoutBindingImpl;
import com.asdc.fushi.databinding.ActivityEditItemtColorLayoutBindingImpl;
import com.asdc.fushi.databinding.ActivityEditItemtFontLayoutBindingImpl;
import com.asdc.fushi.databinding.ActivityEditItemtLayoutBindingImpl;
import com.asdc.fushi.databinding.ActivityFileListBindingImpl;
import com.asdc.fushi.databinding.ActivityFileListDetailsBindingImpl;
import com.asdc.fushi.databinding.ActivityFilterFragmentLayoutBindingImpl;
import com.asdc.fushi.databinding.ActivityI2SetBindingImpl;
import com.asdc.fushi.databinding.ActivityIdPhotoEditLayoutBindingImpl;
import com.asdc.fushi.databinding.ActivityIdPhotoReplaceBackBindingImpl;
import com.asdc.fushi.databinding.ActivityLayoutIdPhotoPreviewBindingImpl;
import com.asdc.fushi.databinding.ActivityLayoutPreviewBindingImpl;
import com.asdc.fushi.databinding.ActivityLocalAlbumBindingImpl;
import com.asdc.fushi.databinding.ActivityLocalAlbumDetailBindingImpl;
import com.asdc.fushi.databinding.ActivityMainBindingImpl;
import com.asdc.fushi.databinding.ActivityMobileSettingBindingImpl;
import com.asdc.fushi.databinding.ActivityPhotoPreviewBindingImpl;
import com.asdc.fushi.databinding.ActivityPictureSelectionBindingImpl;
import com.asdc.fushi.databinding.ActivityPreviewBindingImpl;
import com.asdc.fushi.databinding.ActivityPrint2BindingImpl;
import com.asdc.fushi.databinding.ActivityPrintBindingImpl;
import com.asdc.fushi.databinding.ActivityPrinterBindingImpl;
import com.asdc.fushi.databinding.ActivityPrinterSettingsBindingImpl;
import com.asdc.fushi.databinding.ActivityPrintertypeChooseBindingImpl;
import com.asdc.fushi.databinding.ActivityPrintertypeChooseView1BindingImpl;
import com.asdc.fushi.databinding.ActivityPrintertypeChooseView2BindingImpl;
import com.asdc.fushi.databinding.ActivityRouteSettingsBindingImpl;
import com.asdc.fushi.databinding.ActivitySaveNumberPicturesBindingImpl;
import com.asdc.fushi.databinding.ActivitySplashBindingImpl;
import com.asdc.fushi.databinding.ActivityStartBindingImpl;
import com.asdc.fushi.databinding.ActivityStencilPreviewBindingImpl;
import com.asdc.fushi.databinding.ActivityStencilPrintingBindingImpl;
import com.asdc.fushi.databinding.ActivityTopBindingImpl;
import com.asdc.fushi.databinding.ActivityTopMain2BindingImpl;
import com.asdc.fushi.databinding.ActivityTopMain3BindingImpl;
import com.asdc.fushi.databinding.ActivityTopOldBindingImpl;
import com.asdc.fushi.databinding.ActivityTopPrintBindingImpl;
import com.asdc.fushi.databinding.ActivityUndeterminedPhotosBindingImpl;
import com.asdc.fushi.databinding.ActivityUpdateFirmwareBindingImpl;
import com.asdc.fushi.databinding.ActivityWebviewBindingImpl;
import com.asdc.fushi.databinding.ActivityWifiSettingsBindingImpl;
import com.asdc.fushi.databinding.DialogPrintertypeChooseBindingImpl;
import com.asdc.fushi.databinding.DialogPrintertypeChooseView1BindingImpl;
import com.asdc.fushi.databinding.DialogPrintertypeChooseView2BindingImpl;
import com.asdc.fushi.databinding.FragmentMainBindingImpl;
import com.asdc.fushi.databinding.FragmentMainNew2BindingImpl;
import com.asdc.fushi.databinding.FragmentMainNew3BindingImpl;
import com.asdc.fushi.databinding.FragmentMainNewBindingImpl;
import com.asdc.fushi.databinding.IncludeSplashWebBindingImpl;
import com.asdc.fushi.databinding.LocalAlbumDetailBindingImpl;
import com.asdc.fushi.databinding.LocalAlbumEditLayoutBindingImpl;
import com.asdc.fushi.databinding.LocalTemplateEditsLayoutBindingImpl;
import com.asdc.fushi.databinding.PuzzlePhotoselectLayoutBindingImpl;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/* loaded from: classes.dex */
public class DataBinderMapperImpl extends DataBinderMapper {
    private static final SparseIntArray INTERNAL_LAYOUT_ID_LOOKUP;
    private static final int LAYOUT_ACTIVITYADDDATE = 1;
    private static final int LAYOUT_ACTIVITYADDPRINTER = 2;
    private static final int LAYOUT_ACTIVITYALBUMEDIT = 3;
    private static final int LAYOUT_ACTIVITYAUTOPOWEROFFSETTING = 4;
    private static final int LAYOUT_ACTIVITYBORDERFRAGMENTLAYOUT = 5;
    private static final int LAYOUT_ACTIVITYCLEANMODE = 6;
    private static final int LAYOUT_ACTIVITYDIALOGDEVICELISTLAYOUT = 7;
    private static final int LAYOUT_ACTIVITYDIALOGEDITLAYOUT = 8;
    private static final int LAYOUT_ACTIVITYDIALOGUNDETERMINEDPHOTOSLAYOUT = 9;
    private static final int LAYOUT_ACTIVITYDOCUMENTLAYOUT = 10;
    private static final int LAYOUT_ACTIVITYEDITITEMTCOLORLAYOUT = 11;
    private static final int LAYOUT_ACTIVITYEDITITEMTFONTLAYOUT = 12;
    private static final int LAYOUT_ACTIVITYEDITITEMTLAYOUT = 13;
    private static final int LAYOUT_ACTIVITYFILELIST = 14;
    private static final int LAYOUT_ACTIVITYFILELISTDETAILS = 15;
    private static final int LAYOUT_ACTIVITYFILTERFRAGMENTLAYOUT = 16;
    private static final int LAYOUT_ACTIVITYI2SET = 17;
    private static final int LAYOUT_ACTIVITYIDPHOTOEDITLAYOUT = 18;
    private static final int LAYOUT_ACTIVITYIDPHOTOREPLACEBACK = 19;
    private static final int LAYOUT_ACTIVITYLAYOUTIDPHOTOPREVIEW = 20;
    private static final int LAYOUT_ACTIVITYLAYOUTPREVIEW = 21;
    private static final int LAYOUT_ACTIVITYLOCALALBUM = 22;
    private static final int LAYOUT_ACTIVITYLOCALALBUMDETAIL = 23;
    private static final int LAYOUT_ACTIVITYMAIN = 24;
    private static final int LAYOUT_ACTIVITYMOBILESETTING = 25;
    private static final int LAYOUT_ACTIVITYPHOTOPREVIEW = 26;
    private static final int LAYOUT_ACTIVITYPICTURESELECTION = 27;
    private static final int LAYOUT_ACTIVITYPREVIEW = 28;
    private static final int LAYOUT_ACTIVITYPRINT = 29;
    private static final int LAYOUT_ACTIVITYPRINT2 = 30;
    private static final int LAYOUT_ACTIVITYPRINTER = 31;
    private static final int LAYOUT_ACTIVITYPRINTERSETTINGS = 32;
    private static final int LAYOUT_ACTIVITYPRINTERTYPECHOOSE = 33;
    private static final int LAYOUT_ACTIVITYPRINTERTYPECHOOSEVIEW1 = 34;
    private static final int LAYOUT_ACTIVITYPRINTERTYPECHOOSEVIEW2 = 35;
    private static final int LAYOUT_ACTIVITYROUTESETTINGS = 36;
    private static final int LAYOUT_ACTIVITYSAVENUMBERPICTURES = 37;
    private static final int LAYOUT_ACTIVITYSPLASH = 38;
    private static final int LAYOUT_ACTIVITYSTART = 39;
    private static final int LAYOUT_ACTIVITYSTENCILPREVIEW = 40;
    private static final int LAYOUT_ACTIVITYSTENCILPRINTING = 41;
    private static final int LAYOUT_ACTIVITYTOP = 42;
    private static final int LAYOUT_ACTIVITYTOPMAIN2 = 43;
    private static final int LAYOUT_ACTIVITYTOPMAIN3 = 44;
    private static final int LAYOUT_ACTIVITYTOPOLD = 45;
    private static final int LAYOUT_ACTIVITYTOPPRINT = 46;
    private static final int LAYOUT_ACTIVITYUNDETERMINEDPHOTOS = 47;
    private static final int LAYOUT_ACTIVITYUPDATEFIRMWARE = 48;
    private static final int LAYOUT_ACTIVITYWEBVIEW = 49;
    private static final int LAYOUT_ACTIVITYWIFISETTINGS = 50;
    private static final int LAYOUT_DIALOGPRINTERTYPECHOOSE = 51;
    private static final int LAYOUT_DIALOGPRINTERTYPECHOOSEVIEW1 = 52;
    private static final int LAYOUT_DIALOGPRINTERTYPECHOOSEVIEW2 = 53;
    private static final int LAYOUT_FRAGMENTMAIN = 54;
    private static final int LAYOUT_FRAGMENTMAINNEW = 55;
    private static final int LAYOUT_FRAGMENTMAINNEW2 = 56;
    private static final int LAYOUT_FRAGMENTMAINNEW3 = 57;
    private static final int LAYOUT_INCLUDESPLASHWEB = 58;
    private static final int LAYOUT_LOCALALBUMDETAIL = 59;
    private static final int LAYOUT_LOCALALBUMEDITLAYOUT = 60;
    private static final int LAYOUT_LOCALTEMPLATEEDITSLAYOUT = 61;
    private static final int LAYOUT_PUZZLEPHOTOSELECTLAYOUT = 62;

    static {
        SparseIntArray sparseIntArray = new SparseIntArray(62);
        INTERNAL_LAYOUT_ID_LOOKUP = sparseIntArray;
        sparseIntArray.put(R.layout.activity_add_date, 1);
        sparseIntArray.put(R.layout.activity_add_printer, 2);
        sparseIntArray.put(R.layout.activity_album_edit, 3);
        sparseIntArray.put(R.layout.activity_auto_poweroff_setting, 4);
        sparseIntArray.put(R.layout.activity_border_fragment_layout, 5);
        sparseIntArray.put(R.layout.activity_clean_mode, 6);
        sparseIntArray.put(R.layout.activity_dialog_device_list_layout, 7);
        sparseIntArray.put(R.layout.activity_dialog_edit_layout, 8);
        sparseIntArray.put(R.layout.activity_dialog_undeterminedphotos_layout, 9);
        sparseIntArray.put(R.layout.activity_document_layout, 10);
        sparseIntArray.put(R.layout.activity_edit_itemt_color_layout, 11);
        sparseIntArray.put(R.layout.activity_edit_itemt_font_layout, 12);
        sparseIntArray.put(R.layout.activity_edit_itemt_layout, 13);
        sparseIntArray.put(R.layout.activity_file_list, 14);
        sparseIntArray.put(R.layout.activity_file_list_details, 15);
        sparseIntArray.put(R.layout.activity_filter_fragment_layout, 16);
        sparseIntArray.put(R.layout.activity_i2_set, 17);
        sparseIntArray.put(R.layout.activity_id_photo_edit_layout, 18);
        sparseIntArray.put(R.layout.activity_id_photo_replace_back, 19);
        sparseIntArray.put(R.layout.activity_layout_id_photo_preview, 20);
        sparseIntArray.put(R.layout.activity_layout_preview, 21);
        sparseIntArray.put(R.layout.activity_local_album, 22);
        sparseIntArray.put(R.layout.activity_local_album_detail, 23);
        sparseIntArray.put(R.layout.activity_main, 24);
        sparseIntArray.put(R.layout.activity_mobile_setting, 25);
        sparseIntArray.put(R.layout.activity_photo_preview, 26);
        sparseIntArray.put(R.layout.activity_picture_selection, 27);
        sparseIntArray.put(R.layout.activity_preview, 28);
        sparseIntArray.put(R.layout.activity_print, 29);
        sparseIntArray.put(R.layout.activity_print2, 30);
        sparseIntArray.put(R.layout.activity_printer, 31);
        sparseIntArray.put(R.layout.activity_printer_settings, 32);
        sparseIntArray.put(R.layout.activity_printertype_choose, 33);
        sparseIntArray.put(R.layout.activity_printertype_choose_view1, 34);
        sparseIntArray.put(R.layout.activity_printertype_choose_view2, 35);
        sparseIntArray.put(R.layout.activity_route_settings, 36);
        sparseIntArray.put(R.layout.activity_save_number_pictures, 37);
        sparseIntArray.put(R.layout.activity_splash, 38);
        sparseIntArray.put(R.layout.activity_start, 39);
        sparseIntArray.put(R.layout.activity_stencil_preview, 40);
        sparseIntArray.put(R.layout.activity_stencil_printing, 41);
        sparseIntArray.put(R.layout.activity_top, 42);
        sparseIntArray.put(R.layout.activity_top_main2, 43);
        sparseIntArray.put(R.layout.activity_top_main3, 44);
        sparseIntArray.put(R.layout.activity_top_old, 45);
        sparseIntArray.put(R.layout.activity_top_print, 46);
        sparseIntArray.put(R.layout.activity_undetermined_photos, 47);
        sparseIntArray.put(R.layout.activity_update_firmware, 48);
        sparseIntArray.put(R.layout.activity_webview, 49);
        sparseIntArray.put(R.layout.activity_wifi_settings, 50);
        sparseIntArray.put(R.layout.dialog_printertype_choose, 51);
        sparseIntArray.put(R.layout.dialog_printertype_choose_view1, 52);
        sparseIntArray.put(R.layout.dialog_printertype_choose_view2, 53);
        sparseIntArray.put(R.layout.fragment_main, 54);
        sparseIntArray.put(R.layout.fragment_main_new, 55);
        sparseIntArray.put(R.layout.fragment_main_new2, 56);
        sparseIntArray.put(R.layout.fragment_main_new3, 57);
        sparseIntArray.put(R.layout.include_splash_web, 58);
        sparseIntArray.put(R.layout.local_album_detail, 59);
        sparseIntArray.put(R.layout.local_album_edit_layout, 60);
        sparseIntArray.put(R.layout.local_template_edits_layout, 61);
        sparseIntArray.put(R.layout.puzzle_photoselect_layout, 62);
    }

    private final ViewDataBinding internalGetViewDataBinding0(DataBindingComponent dataBindingComponent, View view, int i, Object obj) {
        switch (i) {
            case 1:
                if ("layout/activity_add_date_0".equals(obj)) {
                    return new ActivityAddDateBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_add_date is invalid. Received: " + obj);
            case 2:
                if ("layout/activity_add_printer_0".equals(obj)) {
                    return new ActivityAddPrinterBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_add_printer is invalid. Received: " + obj);
            case 3:
                if ("layout/activity_album_edit_0".equals(obj)) {
                    return new ActivityAlbumEditBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_album_edit is invalid. Received: " + obj);
            case 4:
                if ("layout/activity_auto_poweroff_setting_0".equals(obj)) {
                    return new ActivityAutoPoweroffSettingBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_auto_poweroff_setting is invalid. Received: " + obj);
            case 5:
                if ("layout/activity_border_fragment_layout_0".equals(obj)) {
                    return new ActivityBorderFragmentLayoutBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_border_fragment_layout is invalid. Received: " + obj);
            case 6:
                if ("layout/activity_clean_mode_0".equals(obj)) {
                    return new ActivityCleanModeBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_clean_mode is invalid. Received: " + obj);
            case 7:
                if ("layout/activity_dialog_device_list_layout_0".equals(obj)) {
                    return new ActivityDialogDeviceListLayoutBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_dialog_device_list_layout is invalid. Received: " + obj);
            case 8:
                if ("layout/activity_dialog_edit_layout_0".equals(obj)) {
                    return new ActivityDialogEditLayoutBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_dialog_edit_layout is invalid. Received: " + obj);
            case 9:
                if ("layout/activity_dialog_undeterminedphotos_layout_0".equals(obj)) {
                    return new ActivityDialogUndeterminedphotosLayoutBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_dialog_undeterminedphotos_layout is invalid. Received: " + obj);
            case 10:
                if ("layout/activity_document_layout_0".equals(obj)) {
                    return new ActivityDocumentLayoutBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_document_layout is invalid. Received: " + obj);
            case 11:
                if ("layout/activity_edit_itemt_color_layout_0".equals(obj)) {
                    return new ActivityEditItemtColorLayoutBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_edit_itemt_color_layout is invalid. Received: " + obj);
            case 12:
                if ("layout/activity_edit_itemt_font_layout_0".equals(obj)) {
                    return new ActivityEditItemtFontLayoutBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_edit_itemt_font_layout is invalid. Received: " + obj);
            case 13:
                if ("layout/activity_edit_itemt_layout_0".equals(obj)) {
                    return new ActivityEditItemtLayoutBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_edit_itemt_layout is invalid. Received: " + obj);
            case 14:
                if ("layout/activity_file_list_0".equals(obj)) {
                    return new ActivityFileListBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_file_list is invalid. Received: " + obj);
            case 15:
                if ("layout/activity_file_list_details_0".equals(obj)) {
                    return new ActivityFileListDetailsBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_file_list_details is invalid. Received: " + obj);
            case 16:
                if ("layout/activity_filter_fragment_layout_0".equals(obj)) {
                    return new ActivityFilterFragmentLayoutBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_filter_fragment_layout is invalid. Received: " + obj);
            case 17:
                if ("layout/activity_i2_set_0".equals(obj)) {
                    return new ActivityI2SetBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_i2_set is invalid. Received: " + obj);
            case 18:
                if ("layout/activity_id_photo_edit_layout_0".equals(obj)) {
                    return new ActivityIdPhotoEditLayoutBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_id_photo_edit_layout is invalid. Received: " + obj);
            case 19:
                if ("layout/activity_id_photo_replace_back_0".equals(obj)) {
                    return new ActivityIdPhotoReplaceBackBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_id_photo_replace_back is invalid. Received: " + obj);
            case 20:
                if ("layout/activity_layout_id_photo_preview_0".equals(obj)) {
                    return new ActivityLayoutIdPhotoPreviewBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_layout_id_photo_preview is invalid. Received: " + obj);
            case 21:
                if ("layout/activity_layout_preview_0".equals(obj)) {
                    return new ActivityLayoutPreviewBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_layout_preview is invalid. Received: " + obj);
            case 22:
                if ("layout/activity_local_album_0".equals(obj)) {
                    return new ActivityLocalAlbumBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_local_album is invalid. Received: " + obj);
            case 23:
                if ("layout/activity_local_album_detail_0".equals(obj)) {
                    return new ActivityLocalAlbumDetailBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_local_album_detail is invalid. Received: " + obj);
            case 24:
                if ("layout/activity_main_0".equals(obj)) {
                    return new ActivityMainBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_main is invalid. Received: " + obj);
            case 25:
                if ("layout/activity_mobile_setting_0".equals(obj)) {
                    return new ActivityMobileSettingBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_mobile_setting is invalid. Received: " + obj);
            case 26:
                if ("layout/activity_photo_preview_0".equals(obj)) {
                    return new ActivityPhotoPreviewBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_photo_preview is invalid. Received: " + obj);
            case 27:
                if ("layout/activity_picture_selection_0".equals(obj)) {
                    return new ActivityPictureSelectionBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_picture_selection is invalid. Received: " + obj);
            case 28:
                if ("layout/activity_preview_0".equals(obj)) {
                    return new ActivityPreviewBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_preview is invalid. Received: " + obj);
            case 29:
                if ("layout/activity_print_0".equals(obj)) {
                    return new ActivityPrintBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_print is invalid. Received: " + obj);
            case 30:
                if ("layout/activity_print2_0".equals(obj)) {
                    return new ActivityPrint2BindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_print2 is invalid. Received: " + obj);
            case 31:
                if ("layout/activity_printer_0".equals(obj)) {
                    return new ActivityPrinterBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_printer is invalid. Received: " + obj);
            case 32:
                if ("layout/activity_printer_settings_0".equals(obj)) {
                    return new ActivityPrinterSettingsBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_printer_settings is invalid. Received: " + obj);
            case 33:
                if ("layout/activity_printertype_choose_0".equals(obj)) {
                    return new ActivityPrintertypeChooseBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_printertype_choose is invalid. Received: " + obj);
            case 34:
                if ("layout/activity_printertype_choose_view1_0".equals(obj)) {
                    return new ActivityPrintertypeChooseView1BindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_printertype_choose_view1 is invalid. Received: " + obj);
            case 35:
                if ("layout/activity_printertype_choose_view2_0".equals(obj)) {
                    return new ActivityPrintertypeChooseView2BindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_printertype_choose_view2 is invalid. Received: " + obj);
            case 36:
                if ("layout/activity_route_settings_0".equals(obj)) {
                    return new ActivityRouteSettingsBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_route_settings is invalid. Received: " + obj);
            case 37:
                if ("layout/activity_save_number_pictures_0".equals(obj)) {
                    return new ActivitySaveNumberPicturesBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_save_number_pictures is invalid. Received: " + obj);
            case 38:
                if ("layout/activity_splash_0".equals(obj)) {
                    return new ActivitySplashBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_splash is invalid. Received: " + obj);
            case 39:
                if ("layout/activity_start_0".equals(obj)) {
                    return new ActivityStartBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_start is invalid. Received: " + obj);
            case 40:
                if ("layout/activity_stencil_preview_0".equals(obj)) {
                    return new ActivityStencilPreviewBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_stencil_preview is invalid. Received: " + obj);
            case 41:
                if ("layout/activity_stencil_printing_0".equals(obj)) {
                    return new ActivityStencilPrintingBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_stencil_printing is invalid. Received: " + obj);
            case 42:
                if ("layout/activity_top_0".equals(obj)) {
                    return new ActivityTopBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_top is invalid. Received: " + obj);
            case 43:
                if ("layout/activity_top_main2_0".equals(obj)) {
                    return new ActivityTopMain2BindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_top_main2 is invalid. Received: " + obj);
            case 44:
                if ("layout/activity_top_main3_0".equals(obj)) {
                    return new ActivityTopMain3BindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_top_main3 is invalid. Received: " + obj);
            case 45:
                if ("layout/activity_top_old_0".equals(obj)) {
                    return new ActivityTopOldBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_top_old is invalid. Received: " + obj);
            case 46:
                if ("layout/activity_top_print_0".equals(obj)) {
                    return new ActivityTopPrintBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_top_print is invalid. Received: " + obj);
            case 47:
                if ("layout/activity_undetermined_photos_0".equals(obj)) {
                    return new ActivityUndeterminedPhotosBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_undetermined_photos is invalid. Received: " + obj);
            case 48:
                if ("layout/activity_update_firmware_0".equals(obj)) {
                    return new ActivityUpdateFirmwareBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_update_firmware is invalid. Received: " + obj);
            case 49:
                if ("layout/activity_webview_0".equals(obj)) {
                    return new ActivityWebviewBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_webview is invalid. Received: " + obj);
            case 50:
                if ("layout/activity_wifi_settings_0".equals(obj)) {
                    return new ActivityWifiSettingsBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for activity_wifi_settings is invalid. Received: " + obj);
            default:
                return null;
        }
    }

    private final ViewDataBinding internalGetViewDataBinding1(DataBindingComponent dataBindingComponent, View view, int i, Object obj) {
        switch (i) {
            case 51:
                if ("layout/dialog_printertype_choose_0".equals(obj)) {
                    return new DialogPrintertypeChooseBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for dialog_printertype_choose is invalid. Received: " + obj);
            case 52:
                if ("layout/dialog_printertype_choose_view1_0".equals(obj)) {
                    return new DialogPrintertypeChooseView1BindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for dialog_printertype_choose_view1 is invalid. Received: " + obj);
            case 53:
                if ("layout/dialog_printertype_choose_view2_0".equals(obj)) {
                    return new DialogPrintertypeChooseView2BindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for dialog_printertype_choose_view2 is invalid. Received: " + obj);
            case 54:
                if ("layout/fragment_main_0".equals(obj)) {
                    return new FragmentMainBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for fragment_main is invalid. Received: " + obj);
            case 55:
                if ("layout/fragment_main_new_0".equals(obj)) {
                    return new FragmentMainNewBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for fragment_main_new is invalid. Received: " + obj);
            case 56:
                if ("layout/fragment_main_new2_0".equals(obj)) {
                    return new FragmentMainNew2BindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for fragment_main_new2 is invalid. Received: " + obj);
            case 57:
                if ("layout/fragment_main_new3_0".equals(obj)) {
                    return new FragmentMainNew3BindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for fragment_main_new3 is invalid. Received: " + obj);
            case 58:
                if ("layout/include_splash_web_0".equals(obj)) {
                    return new IncludeSplashWebBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for include_splash_web is invalid. Received: " + obj);
            case 59:
                if ("layout/local_album_detail_0".equals(obj)) {
                    return new LocalAlbumDetailBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for local_album_detail is invalid. Received: " + obj);
            case 60:
                if ("layout/local_album_edit_layout_0".equals(obj)) {
                    return new LocalAlbumEditLayoutBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for local_album_edit_layout is invalid. Received: " + obj);
            case 61:
                if ("layout/local_template_edits_layout_0".equals(obj)) {
                    return new LocalTemplateEditsLayoutBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for local_template_edits_layout is invalid. Received: " + obj);
            case 62:
                if ("layout/puzzle_photoselect_layout_0".equals(obj)) {
                    return new PuzzlePhotoselectLayoutBindingImpl(dataBindingComponent, view);
                }
                throw new IllegalArgumentException("The tag for puzzle_photoselect_layout is invalid. Received: " + obj);
            default:
                return null;
        }
    }

    @Override // androidx.databinding.DataBinderMapper
    public ViewDataBinding getDataBinder(DataBindingComponent dataBindingComponent, View view, int i) {
        int i2 = INTERNAL_LAYOUT_ID_LOOKUP.get(i);
        if (i2 <= 0) {
            return null;
        }
        Object tag = view.getTag();
        if (tag == null) {
            throw new RuntimeException("view must have a tag");
        }
        int i3 = (i2 - 1) / 50;
        if (i3 == 0) {
            return internalGetViewDataBinding0(dataBindingComponent, view, i2, tag);
        }
        if (i3 != 1) {
            return null;
        }
        return internalGetViewDataBinding1(dataBindingComponent, view, i2, tag);
    }

    @Override // androidx.databinding.DataBinderMapper
    public ViewDataBinding getDataBinder(DataBindingComponent dataBindingComponent, View[] viewArr, int i) {
        if (viewArr == null || viewArr.length == 0 || INTERNAL_LAYOUT_ID_LOOKUP.get(i) <= 0 || viewArr[0].getTag() != null) {
            return null;
        }
        throw new RuntimeException("view must have a tag");
    }

    @Override // androidx.databinding.DataBinderMapper
    public int getLayoutId(String str) {
        Integer num;
        if (str == null || (num = InnerLayoutIdLookup.sKeys.get(str)) == null) {
            return 0;
        }
        return num.intValue();
    }

    @Override // androidx.databinding.DataBinderMapper
    public String convertBrIdToString(int i) {
        return InnerBrLookup.sKeys.get(i);
    }

    @Override // androidx.databinding.DataBinderMapper
    public List<DataBinderMapper> collectDependencies() {
        ArrayList arrayList = new ArrayList(1);
        arrayList.add(new androidx.databinding.library.baseAdapters.DataBinderMapperImpl());
        return arrayList;
    }

    /* loaded from: classes.dex */
    private static class InnerBrLookup {
        static final SparseArray<String> sKeys;

        private InnerBrLookup() {
        }

        static {
            SparseArray<String> sparseArray = new SparseArray<>(1);
            sKeys = sparseArray;
            sparseArray.put(0, "_all");
        }
    }

    /* loaded from: classes.dex */
    private static class InnerLayoutIdLookup {
        static final HashMap<String, Integer> sKeys;

        private InnerLayoutIdLookup() {
        }

        static {
            HashMap<String, Integer> hashMap = new HashMap<>(62);
            sKeys = hashMap;
            hashMap.put("layout/activity_add_date_0", Integer.valueOf(R.layout.activity_add_date));
            hashMap.put("layout/activity_add_printer_0", Integer.valueOf(R.layout.activity_add_printer));
            hashMap.put("layout/activity_album_edit_0", Integer.valueOf(R.layout.activity_album_edit));
            hashMap.put("layout/activity_auto_poweroff_setting_0", Integer.valueOf(R.layout.activity_auto_poweroff_setting));
            hashMap.put("layout/activity_border_fragment_layout_0", Integer.valueOf(R.layout.activity_border_fragment_layout));
            hashMap.put("layout/activity_clean_mode_0", Integer.valueOf(R.layout.activity_clean_mode));
            hashMap.put("layout/activity_dialog_device_list_layout_0", Integer.valueOf(R.layout.activity_dialog_device_list_layout));
            hashMap.put("layout/activity_dialog_edit_layout_0", Integer.valueOf(R.layout.activity_dialog_edit_layout));
            hashMap.put("layout/activity_dialog_undeterminedphotos_layout_0", Integer.valueOf(R.layout.activity_dialog_undeterminedphotos_layout));
            hashMap.put("layout/activity_document_layout_0", Integer.valueOf(R.layout.activity_document_layout));
            hashMap.put("layout/activity_edit_itemt_color_layout_0", Integer.valueOf(R.layout.activity_edit_itemt_color_layout));
            hashMap.put("layout/activity_edit_itemt_font_layout_0", Integer.valueOf(R.layout.activity_edit_itemt_font_layout));
            hashMap.put("layout/activity_edit_itemt_layout_0", Integer.valueOf(R.layout.activity_edit_itemt_layout));
            hashMap.put("layout/activity_file_list_0", Integer.valueOf(R.layout.activity_file_list));
            hashMap.put("layout/activity_file_list_details_0", Integer.valueOf(R.layout.activity_file_list_details));
            hashMap.put("layout/activity_filter_fragment_layout_0", Integer.valueOf(R.layout.activity_filter_fragment_layout));
            hashMap.put("layout/activity_i2_set_0", Integer.valueOf(R.layout.activity_i2_set));
            hashMap.put("layout/activity_id_photo_edit_layout_0", Integer.valueOf(R.layout.activity_id_photo_edit_layout));
            hashMap.put("layout/activity_id_photo_replace_back_0", Integer.valueOf(R.layout.activity_id_photo_replace_back));
            hashMap.put("layout/activity_layout_id_photo_preview_0", Integer.valueOf(R.layout.activity_layout_id_photo_preview));
            hashMap.put("layout/activity_layout_preview_0", Integer.valueOf(R.layout.activity_layout_preview));
            hashMap.put("layout/activity_local_album_0", Integer.valueOf(R.layout.activity_local_album));
            hashMap.put("layout/activity_local_album_detail_0", Integer.valueOf(R.layout.activity_local_album_detail));
            hashMap.put("layout/activity_main_0", Integer.valueOf(R.layout.activity_main));
            hashMap.put("layout/activity_mobile_setting_0", Integer.valueOf(R.layout.activity_mobile_setting));
            hashMap.put("layout/activity_photo_preview_0", Integer.valueOf(R.layout.activity_photo_preview));
            hashMap.put("layout/activity_picture_selection_0", Integer.valueOf(R.layout.activity_picture_selection));
            hashMap.put("layout/activity_preview_0", Integer.valueOf(R.layout.activity_preview));
            hashMap.put("layout/activity_print_0", Integer.valueOf(R.layout.activity_print));
            hashMap.put("layout/activity_print2_0", Integer.valueOf(R.layout.activity_print2));
            hashMap.put("layout/activity_printer_0", Integer.valueOf(R.layout.activity_printer));
            hashMap.put("layout/activity_printer_settings_0", Integer.valueOf(R.layout.activity_printer_settings));
            hashMap.put("layout/activity_printertype_choose_0", Integer.valueOf(R.layout.activity_printertype_choose));
            hashMap.put("layout/activity_printertype_choose_view1_0", Integer.valueOf(R.layout.activity_printertype_choose_view1));
            hashMap.put("layout/activity_printertype_choose_view2_0", Integer.valueOf(R.layout.activity_printertype_choose_view2));
            hashMap.put("layout/activity_route_settings_0", Integer.valueOf(R.layout.activity_route_settings));
            hashMap.put("layout/activity_save_number_pictures_0", Integer.valueOf(R.layout.activity_save_number_pictures));
            hashMap.put("layout/activity_splash_0", Integer.valueOf(R.layout.activity_splash));
            hashMap.put("layout/activity_start_0", Integer.valueOf(R.layout.activity_start));
            hashMap.put("layout/activity_stencil_preview_0", Integer.valueOf(R.layout.activity_stencil_preview));
            hashMap.put("layout/activity_stencil_printing_0", Integer.valueOf(R.layout.activity_stencil_printing));
            hashMap.put("layout/activity_top_0", Integer.valueOf(R.layout.activity_top));
            hashMap.put("layout/activity_top_main2_0", Integer.valueOf(R.layout.activity_top_main2));
            hashMap.put("layout/activity_top_main3_0", Integer.valueOf(R.layout.activity_top_main3));
            hashMap.put("layout/activity_top_old_0", Integer.valueOf(R.layout.activity_top_old));
            hashMap.put("layout/activity_top_print_0", Integer.valueOf(R.layout.activity_top_print));
            hashMap.put("layout/activity_undetermined_photos_0", Integer.valueOf(R.layout.activity_undetermined_photos));
            hashMap.put("layout/activity_update_firmware_0", Integer.valueOf(R.layout.activity_update_firmware));
            hashMap.put("layout/activity_webview_0", Integer.valueOf(R.layout.activity_webview));
            hashMap.put("layout/activity_wifi_settings_0", Integer.valueOf(R.layout.activity_wifi_settings));
            hashMap.put("layout/dialog_printertype_choose_0", Integer.valueOf(R.layout.dialog_printertype_choose));
            hashMap.put("layout/dialog_printertype_choose_view1_0", Integer.valueOf(R.layout.dialog_printertype_choose_view1));
            hashMap.put("layout/dialog_printertype_choose_view2_0", Integer.valueOf(R.layout.dialog_printertype_choose_view2));
            hashMap.put("layout/fragment_main_0", Integer.valueOf(R.layout.fragment_main));
            hashMap.put("layout/fragment_main_new_0", Integer.valueOf(R.layout.fragment_main_new));
            hashMap.put("layout/fragment_main_new2_0", Integer.valueOf(R.layout.fragment_main_new2));
            hashMap.put("layout/fragment_main_new3_0", Integer.valueOf(R.layout.fragment_main_new3));
            hashMap.put("layout/include_splash_web_0", Integer.valueOf(R.layout.include_splash_web));
            hashMap.put("layout/local_album_detail_0", Integer.valueOf(R.layout.local_album_detail));
            hashMap.put("layout/local_album_edit_layout_0", Integer.valueOf(R.layout.local_album_edit_layout));
            hashMap.put("layout/local_template_edits_layout_0", Integer.valueOf(R.layout.local_template_edits_layout));
            hashMap.put("layout/puzzle_photoselect_layout_0", Integer.valueOf(R.layout.puzzle_photoselect_layout));
        }
    }
}
