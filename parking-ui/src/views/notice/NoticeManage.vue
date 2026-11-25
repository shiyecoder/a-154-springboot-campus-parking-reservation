<template>
  <!-- 公告管理页面 -->
  <div class="notice-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline>
        <!-- 标题搜索 -->
        <el-form-item label="标题">
          <el-input
            v-model="searchForm.title"
            placeholder="请输入公告标题"
            clearable
          />
        </el-form-item>
        <!-- 状态筛选（仅管理员） -->
        <el-form-item label="状态" v-if="isAdmin">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 180px"
          >
            <el-option label="全部" value="" />
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
          </el-select>
        </el-form-item>
        <!-- 操作按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 -->
    <el-card class="table-card" shadow="never">
      <!-- 添加按钮（仅管理员） -->
      <div class="table-header" v-if="isAdmin">
        <el-button type="primary" @click="showAddDialog">
          <el-icon><Plus /></el-icon>添加公告
        </el-button>
      </div>

      <!-- 公告列表表格 -->
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="title" label="标题" show-overflow-tooltip />
        <el-table-column prop="noticeType" label="公告类型">
          <template #default="{ row }">
            {{ noticeTypeMap[row.noticeType] || row.noticeType }}
          </template>
        </el-table-column>
        <el-table-column prop="publisherName" label="发布者" />
        <el-table-column prop="status" label="状态" v-if="isAdmin">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="info">草稿</el-tag>
            <el-tag v-else type="success">已发布</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间">
          <template #default="{ row }">
            {{ proxy.$formatDate(row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间">
          <template #default="{ row }">
            {{ proxy.$formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" v-if="isAdmin">
          <template #default="{ row }">
            <el-button type="primary" link @click="showEditDialog(row)">编辑</el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              @click="handlePublish(row)"
            >发布</el-button>
            <el-button
              v-else
              type="warning"
              link
              @click="handleRevoke(row)"
            >撤回</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="searchForm.pageNum"
          v-model:page-size="searchForm.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 添加/编辑公告对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑公告' : '添加公告'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <!-- 公告标题 -->
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <!-- 公告内容 -->
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告内容"
          />
        </el-form-item>
        <!-- 公告类型 -->
        <el-form-item label="公告类型" prop="noticeType">
          <el-select
            v-model="form.noticeType"
            placeholder="请选择公告类型"
            style="width: 180px"
          >
            <el-option label="系统公告" value="system" />
            <el-option label="活动通知" value="activity" />
            <el-option label="维护通知" value="maintenance" />
          </el-select>
        </el-form-item>
        <!-- 状态 -->
        <el-form-item label="状态" prop="status">
          <el-select
            v-model="form.status"
            placeholder="请选择状态"
            style="width: 180px"
          >
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, getCurrentInstance } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getNoticeList, addNotice, updateNotice, deleteNotice, publishNotice, revokeNotice } from '@/api/notice'
import { useUserStore } from '@/store/user'

const { proxy } = getCurrentInstance()
const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

// 公告类型映射表
const noticeTypeMap = {
  system: '系统公告',
  activity: '活动通知',
  maintenance: '维护通知'
}

// ==================== 搜索与列表 ====================

// 搜索表单数据
const searchForm = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '',
  status: ''
})

// 表格数据
const tableData = ref([])
// 数据总数
const total = ref(0)
// 加载状态
const loading = ref(false)

/**
 * 加载公告列表数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const params = { ...searchForm }
    if (!isAdmin.value) {
      params.status = 1
    }
    const res = await getNoticeList(params)
    if (res.data.code === 200) {
      tableData.value = res.data.data.list
      total.value = res.data.data.total
    }
  } catch (error) {
    console.error('加载公告列表失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 搜索按钮点击 - 重置页码后查询
 */
const handleSearch = () => {
  searchForm.pageNum = 1
  loadData()
}

/**
 * 重置搜索条件
 */
const handleReset = () => {
  searchForm.title = ''
  searchForm.status = ''
  searchForm.pageNum = 1
  loadData()
}

// ==================== 添加/编辑公告 ====================

// 对话框可见性
const dialogVisible = ref(false)
// 是否为编辑模式
const isEdit = ref(false)
// 表单引用
const formRef = ref(null)
// 提交按钮加载状态
const submitLoading = ref(false)

// 表单数据
const form = reactive({
  id: null,
  title: '',
  content: '',
  noticeType: '',
  status: 0
})

// 表单校验规则
const formRules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }],
  noticeType: [{ required: true, message: '请选择公告类型', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

/**
 * 重置表单数据
 */
const resetForm = () => {
  form.id = null
  form.title = ''
  form.content = ''
  form.noticeType = ''
  form.status = 0
}

/**
 * 显示添加公告对话框
 */
const showAddDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

/**
 * 显示编辑公告对话框
 */
const showEditDialog = (row) => {
  isEdit.value = true
  // 填充表单数据
  form.id = row.id
  form.title = row.title
  form.content = row.content
  form.noticeType = row.noticeType
  form.status = row.status
  dialogVisible.value = true
}

/**
 * 提交添加或编辑公告
 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      let res
      if (isEdit.value) {
        // 编辑模式 - 更新公告
        res = await updateNotice(form)
      } else {
        // 添加模式 - 新增公告
        res = await addNotice(form)
      }
      if (res.data.code === 200) {
        ElMessage.success(isEdit.value ? '编辑成功' : '添加成功')
        dialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(res.data.message || '操作失败')
      }
    } catch (error) {
      console.error('提交公告失败:', error)
    } finally {
      submitLoading.value = false
    }
  })
}

// ==================== 发布/撤回/删除 ====================

/**
 * 发布公告
 */
const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm('确定要发布该公告吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    const res = await publishNotice(row.id)
    if (res.data.code === 200) {
      ElMessage.success('发布成功')
      loadData()
    } else {
      ElMessage.error(res.data.message || '发布失败')
    }
  } catch (error) {
    // 用户取消操作
    if (error !== 'cancel') {
      console.error('发布公告失败:', error)
    }
  }
}

/**
 * 撤回公告
 */
const handleRevoke = async (row) => {
  try {
    await ElMessageBox.confirm('确定要撤回该公告吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await revokeNotice(row.id)
    if (res.data.code === 200) {
      ElMessage.success('撤回成功')
      loadData()
    } else {
      ElMessage.error(res.data.message || '撤回失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('撤回公告失败:', error)
    }
  }
}

/**
 * 删除公告
 */
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该公告吗？删除后不可恢复。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteNotice(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    } else {
      ElMessage.error(res.data.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除公告失败:', error)
    }
  }
}

// 页面挂载时加载数据
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 搜索卡片底部间距 */
.search-card {
  margin-bottom: 16px;
}

/* 表格顶部工具栏 */
.table-header {
  margin-bottom: 16px;
}

/* 分页组件容器 */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
